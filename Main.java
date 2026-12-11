import java.sql.*;
import java.util.*;

public class Main {

    static final Scanner input = new Scanner(System.in);
    static final double HARGA_PAKET = 8000;

    public static void main(String[] args) {
        try {
            inputBarang();
            transaksiPenjualan();
        } catch (SQLException e) {
            System.out.println("Error database: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Menampilkan pertanyaan lalu membaca jawaban
    static String tanya(String label) {
        System.out.print(label);
        return input.nextLine().trim();
    }

    // ===== 1. Input data barang =====
    static void inputBarang() throws SQLException {
        System.out.println("=== INPUT DATA BARANG ===");

        String id = tanya("ID Barang   : ");
        String nama = tanya("Nama Barang : ");
        double harga = Double.parseDouble(tanya("Harga       : "));
        int stok = Integer.parseInt(tanya("Stok        : "));

        simpanBarang(new Barang(id, nama, harga, stok));
        System.out.println("Data barang berhasil disimpan!");
    }

    // ===== 2. Transaksi penjualan =====
    static void transaksiPenjualan() throws SQLException {
        System.out.println("\n=== TRANSAKSI PENJUALAN ===");

        String kodeMember = tanya("Kode Member (kosong jika non-member): ");
        boolean member = !kodeMember.isEmpty();
        boolean paket = tanya("Pilih Paket Bundling? (Y/T): ").equalsIgnoreCase("Y");

        List<Barang> items = new ArrayList<>();
        int jumlah = 1;
        double total;

        if (paket) {
            System.out.println("Pilih Paket: 1. Hemat Sehat (Aqua + Roti) - Rp 8.000");
            siapkanRoti();
            items.add(cariBarang("BRG001")); // Aqua
            items.add(cariBarang("BRG002")); // Roti
            total = HARGA_PAKET;
        } else {
            Barang barang = cariBarang(tanya("ID Barang     : "));
            jumlah = Integer.parseInt(tanya("Jumlah        : "));

            if (jumlah <= 0) {
                throw new IllegalArgumentException("Jumlah harus lebih dari 0!");
            }

            items.add(barang);
            total = barang.getHarga() * jumlah;
        }

        // Diskon member 10%
        double diskon = member ? total * 0.10 : 0;

        System.out.println("Total Belanja : " + PenjualanReguler.rupiah(total));
        System.out.println("Diskon Member : " + PenjualanReguler.rupiah(diskon));
        System.out.println("Total Bayar   : " + PenjualanReguler.rupiah(total - diskon));

        String metode = tanya("Metode Bayar  : ");

        // Polymorphism: satu tipe interface, objeknya bisa berbeda
        Transaksi transaksi;

        if (member) {
            transaksi = new PenjualanMember(items, jumlah, total, metode);
        } else {
            transaksi = new PenjualanReguler(items, jumlah, total, metode);
        }

        transaksi.prosesTransaksi();
    }

    // ===== Akses database =====
    static void simpanBarang(Barang barang) throws SQLException {
        // Jika ID sudah ada, datanya diperbarui
        String sql = "INSERT INTO barang VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE nama_barang = VALUES(nama_barang), "
                + "harga = VALUES(harga), stok = VALUES(stok)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getIdBarang());
            ps.setString(2, barang.getNamaBarang());
            ps.setDouble(3, barang.getHarga());
            ps.setInt(4, barang.getStok());
            ps.executeUpdate();
        }
    }

    // Roti dibutuhkan untuk paket, ditambahkan jika belum ada
    static void siapkanRoti() throws SQLException {
        String sql = "INSERT IGNORE INTO barang VALUES ('BRG002', 'Roti', 5000, 50)";

        try (Connection conn = KoneksiDB.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    static Barang cariBarang(String id) throws SQLException {
        String sql = "SELECT * FROM barang WHERE id_barang = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Barang(
                            rs.getString("id_barang"),
                            rs.getString("nama_barang"),
                            rs.getDouble("harga"),
                            rs.getInt("stok"));
                }
            }
        }

        throw new IllegalArgumentException("Barang " + id + " tidak ditemukan!");
    }
}
