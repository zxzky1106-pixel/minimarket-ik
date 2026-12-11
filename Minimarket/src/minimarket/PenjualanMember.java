
package minimarket;

public class PenjualanMember implements Transaksi {

    @Override
    public void prosesTransaksi() {
        ProsesPenjualan.jalankan(true);
    }

}
