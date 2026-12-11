public class Barang {

    // ===== Atribut =====
    private String idBarang;
    private String namaBarang;
    private double harga;
    private int stok;

    // ===== Constructor =====
    public Barang(String idBarang, String namaBarang, double harga, int stok) {
        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        this.harga = harga;
        this.stok = stok;
    }

    // ===== Getter =====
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

    // ===== Setter =====
    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    // ===== Pengelolaan stok =====
    public void kurangiStok(int jumlah) {
        if (stok >= jumlah) {
            stok -= jumlah;
        } else {
            throw new IllegalArgumentException("Stok tidak mencukupi!");
        }
    }

    public void tambahStok(int jumlah) {
        stok += jumlah;
    }
}
