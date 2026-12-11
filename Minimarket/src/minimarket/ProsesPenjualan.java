
package minimarket;

import java.sql.*;
import java.util.*;

public class ProsesPenjualan {

    private static class Item {
        String id, nama;
        int jumlah;
        double harga, subtotal;

        Item(String id, String nama, int jumlah, double harga) {
            this.id = id;
            this.nama = nama;
            this.jumlah = jumlah;
            this.harga = harga;
            this.subtotal = jumlah * harga;
        }
    }

    public static void jalankan(boolean member) {

        Scanner sc = Main.input;
        Connection conn = KoneksiDB.getConnection();

        if (conn == null) {
            return;
        }

        try {
            List<Item> items = new ArrayList<>();

            System.out.println("\n=== TRANSAKSI PENJUALAN ===");

            System.out.print("Kode Member (kosong jika non-member): ");
            String kodeMember = sc.nextLine();

            if (member && kodeMember.trim().isEmpty()) {
                System.out.println("Kode member wajib diisi!");
                return;
            }

            System.out.print("Pilih Paket Bundling? (Y/T): ");
            String bundling = sc.nextLine();

            if (bundling.equalsIgnoreCase("Y")) {

                Item aqua = cariBarang(conn, "Aqua 600ml");
                Item roti = cariBarang(conn, "Roti");

                if (aqua == null || roti == null) {
                    System.out.println("Aqua 600ml dan Roti harus tersedia!");
                    return;
                }

                if (!stokCukup(conn, aqua.id, 1)
                        || !stokCukup(conn, roti.id, 1)) {
                    System.out.println("Stok tidak mencukupi!");
                    return;
                }

                items.add(new Item(aqua.id, aqua.nama, 1, 4000));
                items.add(new Item(roti.id, roti.nama, 1, 4000));

            } else {

                tampilkanBarang(conn);

                System.out.print("Masukkan ID Barang: ");
                String id = sc.nextLine();

                Item barang = cariBarangById(conn, id);

                if (barang == null) {
                    System.out.println("Barang tidak ditemukan!");
                    return;
                }

                System.out.print("Jumlah: ");
                int jumlah = Integer.parseInt(sc.nextLine());

                if (jumlah <= 0 || !stokCukup(conn, id, jumlah)) {
                    System.out.println("Stok tidak mencukupi!");
                    return;
                }

                items.add(new Item(
                        barang.id, barang.nama,
                        jumlah, barang.harga));
            }

            double total = 0;

            for (Item item : items) {
                total += item.subtotal;
            }

            double diskon = member ? total * 0.10 : 0;
            double totalBayar = total - diskon;

            System.out.println("\nTotal Belanja: Rp " + format(total));
            System.out.println("Diskon: Rp " + format(diskon));
            System.out.println("Total Bayar: Rp " + format(totalBayar));

            System.out.print("Metode Bayar (Tunai/Transfer/E-Wallet): ");
            String metode = sc.nextLine();

            if (metode.trim().isEmpty()) {
                metode = "Tunai";
            }

            conn.setAutoCommit(false);

            String kode = "TRS" + (System.currentTimeMillis() % 1000000);

            String sql = "INSERT INTO transaksi "
                    + "(kode_transaksi,total,diskon,total_bayar,"
                    + "metode_pembayaran,status_member) "
                    + "VALUES (?,?,?,?,?,?)";

            int idTransaksi;

            try (PreparedStatement ps = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, kode);
                ps.setDouble(2, total);
                ps.setDouble(3, diskon);
                ps.setDouble(4, totalBayar);
                ps.setString(5, metode);
                ps.setString(6, member ? "MEMBER" : "NON");

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    idTransaksi = rs.getInt(1);
                }
            }

            String detail = "INSERT INTO detail_transaksi "
                    + "(id_transaksi,id_barang,jumlah,harga,subtotal) "
                    + "VALUES (?,?,?,?,?)";

            try (PreparedStatement ps = conn.prepareStatement(detail)) {

                for (Item item : items) {

                    ps.setInt(1, idTransaksi);
                    ps.setString(2, item.id);
                    ps.setInt(3, item.jumlah);
                    ps.setDouble(4, item.harga);
                    ps.setDouble(5, item.subtotal);

                    ps.executeUpdate();

                    String update = "UPDATE barang "
                            + "SET stok = stok - ? "
                            + "WHERE id_barang = ? AND stok >= ?";

                    try (PreparedStatement up =
                            conn.prepareStatement(update)) {

                        up.setInt(1, item.jumlah);
                        up.setString(2, item.id);
                        up.setInt(3, item.jumlah);

                        if (up.executeUpdate() == 0) {
                            throw new SQLException("Stok tidak mencukupi!");
                        }
                    }
                }
            }

            conn.commit();

            System.out.println("\n===== STRUK TRANSAKSI =====");
            System.out.println("No. Transaksi: " + kode);
            System.out.println("Tanggal: " + new java.util.Date());

            for (Item item : items) {
                System.out.println(item.nama + " x " + item.jumlah);
            }

            System.out.println("Total: Rp " + format(total));
            System.out.println("Diskon: Rp " + format(diskon));
            System.out.println("Total Bayar: Rp " + format(totalBayar));
            System.out.println("Metode Bayar: " + metode);
            System.out.println("Terima kasih!");

        } catch (Exception e) {

            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

            System.out.println("Transaksi gagal: " + e.getMessage());

        } finally {

            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static Item cariBarang(Connection c, String nama)
            throws SQLException {

        String sql = "SELECT id_barang,nama_barang,harga "
                + "FROM barang WHERE LOWER(nama_barang)=LOWER(?) LIMIT 1";

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, nama);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Item(
                            rs.getString(1),
                            rs.getString(2),
                            1,
                            rs.getDouble(3));
                }
            }
        }

        return null;
    }

    private static Item cariBarangById(Connection c, String id)
            throws SQLException {

        String sql = "SELECT id_barang,nama_barang,harga "
                + "FROM barang WHERE id_barang=?";

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Item(
                            rs.getString(1),
                            rs.getString(2),
                            1,
                            rs.getDouble(3));
                }
            }
        }

        return null;
    }

    private static boolean stokCukup(
            Connection c, String id, int jumlah)
            throws SQLException {

        String sql = "SELECT stok FROM barang WHERE id_barang=?";

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) >= jumlah;
            }
        }
    }

    private static void tampilkanBarang(Connection c)
            throws SQLException {

        System.out.println("\n=== DAFTAR BARANG ===");

        String sql = "SELECT * FROM barang";

        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                System.out.println(
                        rs.getString("id_barang") + " | "
                        + rs.getString("nama_barang") + " | Rp "
                        + format(rs.getDouble("harga")) + " | Stok: "
                        + rs.getInt("stok"));
            }
        }
    }

    private static String format(double angka) {
        return String.format("%,.0f", angka).replace(',', '.');
    }
}

