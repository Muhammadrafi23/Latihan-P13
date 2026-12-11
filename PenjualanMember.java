import java.util.List;

public class PenjualanMember implements Transaksi {

    private final List<Barang> items;
    private final int jumlah;
    private final double total;
    private final String metode;

    public PenjualanMember(List<Barang> items, int jumlah, double total, String metode) {
        this.items = items;
        this.jumlah = jumlah;
        this.total = total;
        this.metode = metode;
    }

    @Override
    public void prosesTransaksi() {
        System.out.println("\n=== PENJUALAN MEMBER ===");
        double diskon = total * 0.10; // diskon member 10%
        PenjualanReguler.simpanDanCetak(items, jumlah, total, diskon, metode, "MEMBER");
    }
}
