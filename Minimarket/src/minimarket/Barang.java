
package minimarket;

public class Barang {

    private String idBarang;
    private String namaBarang;
    private double harga;
    private int stok;

    public Barang(String idBarang, String namaBarang,
                  double harga, int stok) {

        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        this.harga = harga;
        this.stok = stok;
    }

    public String getIdBarang() {
        return idBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public double getHarga() {
        return harga;
    }

    public int getStok() {
        return stok;
    }

    public void kurangiStok(int jumlah) {
        if (jumlah <= 0 || stok < jumlah) {
            throw new IllegalArgumentException(
                    "Stok tidak mencukupi!");
        }

        stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah harus lebih dari 0!");
        }

        stok += jumlah;
    }
}
