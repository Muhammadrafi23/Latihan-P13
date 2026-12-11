import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class PenjualanReguler implements Transaksi {

    private final List<Barang> items;
    private final int jumlah;
    private final double total;
    private final String metode;

    public PenjualanReguler(List<Barang> items, int jumlah, double total, String metode) {
        this.items = items;
        this.jumlah = jumlah;
        this.total = total;
        this.metode = metode;
    }

    @Override
    public void prosesTransaksi() {
        System.out.println("\n=== PENJUALAN REGULER ===");
        simpanDanCetak(items, jumlah, total, 0, metode, "REGULER");
    }

    // Format angka menjadi Rupiah, contoh: Rp 8.000
    static String rupiah(double nilai) {
        return String.format(Locale.GERMANY, "Rp %,.0f", nilai);
    }

    // ===== Proses utama (dipakai juga oleh PenjualanMember) =====
    static void simpanDanCetak(List<Barang> items, int jumlah, double total,
                               double diskon, String metode, String status) {
        try (Connection conn = KoneksiDB.getConnection()) {
            // Semua data tersimpan, atau tidak sama sekali
            conn.setAutoCommit(false);

            try {
                String kode = buatKode(conn);
                int idTransaksi = simpanTransaksi(conn, kode, total, diskon, metode, status);

                for (Barang barang : items) {
                    barang.kurangiStok(jumlah);
                    simpanDetail(conn, idTransaksi, barang, jumlah);
                    updateStok(conn, barang);
                }

                conn.commit();
                cetakStruk(kode, items.get(0), jumlah, total, diskon);
            } catch (SQLException | IllegalArgumentException e) {
                conn.rollback();
                System.out.println("Transaksi gagal: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Koneksi DB gagal: " + e.getMessage());
        }
    }

    // Membuat nomor transaksi: TRS001, TRS002, dan seterusnya
    private static String buatKode(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(kode_transaksi, 4) AS UNSIGNED)), 0) + 1 "
                + "FROM transaksi";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return String.format("TRS%03d", rs.getInt(1));
        }
    }

    // Menyimpan ke tabel transaksi, lalu mengembalikan id-nya
    private static int simpanTransaksi(Connection conn, String kode, double total, double diskon,
                                       String metode, String status) throws SQLException {
        String sql = "INSERT INTO transaksi (kode_transaksi, total, diskon, total_bayar, "
                + "metode_pembayaran, status_member) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kode);
            ps.setDouble(2, total);
            ps.setDouble(3, diskon);
            ps.setDouble(4, total - diskon);
            ps.setString(5, metode);
            ps.setString(6, status);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static void simpanDetail(Connection conn, int idTransaksi, Barang barang,
                                     int jumlah) throws SQLException {
        String sql = "INSERT INTO detail_transaksi (id_transaksi, id_barang, jumlah, harga, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            ps.setString(2, barang.getIdBarang());
            ps.setInt(3, jumlah);
            ps.setDouble(4, barang.getHarga());
            ps.setDouble(5, barang.getHarga() * jumlah);
            ps.executeUpdate();
        }
    }

    private static void updateStok(Connection conn, Barang barang) throws SQLException {
        String sql = "UPDATE barang SET stok = ? WHERE id_barang = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, barang.getStok());
            ps.setString(2, barang.getIdBarang());
            ps.executeUpdate();
        }
    }

    private static void cetakStruk(String kode, Barang item, int jumlah,
                                   double total, double diskon) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String tanggal = LocalDateTime.now().format(format);

        System.out.println("\n=== STRUK TRANSAKSI ===");
        System.out.println("No. Transaksi : " + kode);
        System.out.println("Tanggal       : " + tanggal);
        System.out.println("Item          : " + item.getNamaBarang() + " x " + jumlah);
        System.out.println("Total         : " + rupiah(total));
        System.out.println("Diskon        : " + rupiah(diskon));
        System.out.println("Bayar         : " + rupiah(total - diskon));
        System.out.println("Terima Kasih... :)");
    }
}
