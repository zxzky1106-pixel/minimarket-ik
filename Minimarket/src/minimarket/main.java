
package minimarket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class Main {
    
    static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        int pilihan;

        do {
            System.out.println("\n===== SISTEM MINIMARKET =====");
            System.out.println("1. Input Data Barang");
            System.out.println("2. Transaksi Penjualan Reguler");
            System.out.println("3. Transaksi Penjualan Member");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");

            try {
                pilihan = Integer.parseInt(input.nextLine());
            } catch (NumberFormatException e) {
                pilihan = -1;
            }

            switch (pilihan) {
                case 1:
                    inputBarang(input);
                    break;

                case 2:
                    Transaksi reguler = new PenjualanReguler();
                    reguler.prosesTransaksi();
                    break;

                case 3:
                    Transaksi member = new PenjualanMember();
                    member.prosesTransaksi();
                    break;

                case 0:
                    System.out.println("Program selesai. Terima kasih.");
                    break;

                default:
                    System.out.println("Pilihan tidak tersedia.");
            }

        } while (pilihan != 0);

        input.close();
    }

    private static void inputBarang(Scanner input) {
        System.out.println("\n=== INPUT DATA BARANG ===");

        System.out.print("ID Barang: ");
        String id = input.nextLine();

        System.out.print("Nama Barang: ");
        String nama = input.nextLine();

        try {
            System.out.print("Harga: ");
            double harga = Double.parseDouble(input.nextLine());

            System.out.print("Stok: ");
            int stok = Integer.parseInt(input.nextLine());

            String sql = "INSERT INTO barang "
                    + "(id_barang,nama_barang,harga,stok) "
                    + "VALUES (?,?,?,?)";

            try (Connection conn = KoneksiDB.getConnection()) {
                if (conn == null) {
                    return;
                }

                try (PreparedStatement ps =
                        conn.prepareStatement(sql)) {

                    ps.setString(1, id);
                    ps.setString(2, nama);
                    ps.setDouble(3, harga);
                    ps.setInt(4, stok);

                    ps.executeUpdate();

                    System.out.println(
                            "Data barang berhasil disimpan!");
                }
            }

        } catch (Exception e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }
}
