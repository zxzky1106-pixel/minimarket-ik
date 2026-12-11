
package minimarket;

public class PenjualanReguler implements Transaksi {

    @Override
    public void prosesTransaksi() {
        ProsesPenjualan.jalankan(false);
    }

}
