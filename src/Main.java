import java.sql.*;
import java.util.Scanner;

/**
 * Aplikasi CLI Sederhana - Toko Retail
 * Database : toko_retail (SQLite -> toko_retail.db)
 * Menu     : 1. Tampil Semua Data
 *            2. Tambah Data
 *            3. Cari Data
 *            4. Ubah Data
 *            5. Hapus Data
 *            0. Keluar
 */
public class Main {

    private static final String DB_URL = "jdbc:sqlite:toko_retail.db";
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            System.setOut(new java.io.PrintStream(System.out, true, "UTF-8"));
        } catch (java.io.UnsupportedEncodingException ignored) {
        }
        initDb();

        boolean running = true;
        while (running) {
            clearScreen();
            tampilkanMenu();
            System.out.print("Pilihan : ");
            String pilihan = scanner.nextLine().trim();

            switch (pilihan) {
                case "1":
                    clearScreen();
                    tampilSemuaData();
                    break;
                case "2":
                    clearScreen();
                    tambahData();
                    break;
                case "3":
                    clearScreen();
                    cariData();
                    break;
                case "4":
                    clearScreen();
                    ubahData();
                    break;
                case "5":
                    clearScreen();
                    hapusData();
                    break;
                case "0":
                    System.out.println("\nTerima kasih telah menggunakan Aplikasi Toko Retail. Sampai jumpa!");
                    running = false;
                    break;
                default:
                    System.out.println("\nPilihan tidak valid. Silakan coba lagi.");
                    pause();
            }
        }
    }

    // ------------------------------------------------------------------
    // DATABASE
    // ------------------------------------------------------------------
    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private static void initDb() {
        String createTable = "CREATE TABLE IF NOT EXISTS barang (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "kode TEXT NOT NULL UNIQUE," +
                "nama_barang TEXT NOT NULL," +
                "harga INTEGER NOT NULL," +
                "stok INTEGER NOT NULL)";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createTable);

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total FROM barang");
            int total = rs.next() ? rs.getInt("total") : 0;

            if (total == 0) {
                String insert = "INSERT INTO barang (kode, nama_barang, harga, stok) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insert)) {
                    Object[][] dataAwal = {
                            {"B001", "Roti Tawar", 10000, 100},
                            {"B002", "Malkist", 2000, 100},
                            {"B003", "Kopi Kapal Api", 3000, 100}
                    };
                    for (Object[] d : dataAwal) {
                        ps.setString(1, (String) d[0]);
                        ps.setString(2, (String) d[1]);
                        ps.setInt(3, (Integer) d[2]);
                        ps.setInt(4, (Integer) d[3]);
                        ps.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal inisialisasi database: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // UTIL TAMPILAN
    // ------------------------------------------------------------------
    private static void clearScreen() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }

    private static void tampilkanHeader(String judul) {
        int lebar = judul.length() + 4;
        System.out.println("+" + "-".repeat(lebar) + "+");
        System.out.println("|  " + judul + "  |");
        System.out.println("+" + "-".repeat(lebar) + "+");
        System.out.println();
    }

    private static void tampilkanMenu() {
        System.out.println("+" + "-".repeat(23) + "+");
        System.out.println("|  MENU TOKO RETAIL     |");
        System.out.println("+" + "-".repeat(23) + "+");
        System.out.println();
        System.out.println("  1. Tampil Semua Data");
        System.out.println("  2. Tambah Data");
        System.out.println("  3. Cari Data");
        System.out.println("  4. Ubah Data");
        System.out.println("  5. Hapus Data");
        System.out.println("  0. Keluar");
        System.out.println();
    }

    private static void tampilkanTabel(ResultSet rs, String judul) throws SQLException {
        int[] widths = {3, 6, 20, 10, 6};
        int totalWidth = widths[0] + widths[1] + widths[2] + widths[3] + widths[4] + (widths.length - 1) + 4;

        java.util.List<Object[]> rows = new java.util.ArrayList<>();
        while (rs.next()) {
            rows.add(new Object[]{
                    rs.getString("kode"),
                    rs.getString("nama_barang"),
                    rs.getInt("harga"),
                    rs.getInt("stok")
            });
        }

        if (rows.isEmpty()) {
            System.out.println("Data tidak ditemukan.\n");
            return;
        }

        System.out.println(center(judul, totalWidth));
        System.out.println("-".repeat(totalWidth));
        System.out.printf("%-3s| %-6s| %-20s| %10s | %6s%n", "#", "Kode", "Nama Barang", "Harga", "Stok");
        System.out.println("-".repeat(totalWidth));

        int no = 1;
        for (Object[] row : rows) {
            System.out.printf("%-3d| %-6s| %-20s| %10d | %6d%n",
                    no++, row[0], row[1], row[2], row[3]);
        }
        System.out.println("-".repeat(totalWidth));
        System.out.println("Total: " + rows.size() + " barang\n");
    }

    private static String center(String text, int width) {
        int padding = Math.max(0, (width - text.length()) / 2);
        return " ".repeat(padding) + text;
    }

    private static void pause() {
        System.out.print("\nTekan ENTER untuk kembali ke menu...");
        scanner.nextLine();
    }

    // ------------------------------------------------------------------
    // FITUR CRUD
    // ------------------------------------------------------------------
    private static void tampilSemuaData() {
        tampilkanHeader("DAFTAR BARANG TOKO RETAIL");
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM barang ORDER BY id")) {
            tampilkanTabel(rs, "DAFTAR BARANG TOKO RETAIL");
        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        }
        pause();
    }

    private static void tambahData() {
        tampilkanHeader("TAMBAH DATA BARANG");

        System.out.print("Kode Barang   : ");
        String kode = scanner.nextLine().trim();
        System.out.print("Nama Barang   : ");
        String nama = scanner.nextLine().trim();

        if (kode.isEmpty() || nama.isEmpty()) {
            System.out.println("\nKode dan Nama Barang tidak boleh kosong!");
            pause();
            return;
        }

        int harga, stok;
        try {
            System.out.print("Harga         : ");
            harga = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Stok          : ");
            stok = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("\nHarga dan Stok harus berupa angka!");
            pause();
            return;
        }

        String sql = "INSERT INTO barang (kode, nama_barang, harga, stok) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setInt(3, harga);
            ps.setInt(4, stok);
            ps.executeUpdate();
            System.out.println("\nData '" + nama + "' berhasil ditambahkan.");
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
                System.out.println("\nKode '" + kode + "' sudah digunakan. Gunakan kode lain.");
            } else {
                System.out.println("\nTerjadi kesalahan: " + e.getMessage());
            }
        }
        pause();
    }

    private static void cariData() {
        tampilkanHeader("CARI DATA BARANG");
        System.out.print("Masukkan Kode / Nama Barang: ");
        String kataKunci = scanner.nextLine().trim();

        String sql = "SELECT * FROM barang WHERE kode LIKE ? OR nama_barang LIKE ? ORDER BY id";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + kataKunci + "%");
            ps.setString(2, "%" + kataKunci + "%");
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println();
                tampilkanTabel(rs, "HASIL PENCARIAN");
            }
        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        }
        pause();
    }

    private static void ubahData() {
        tampilkanHeader("UBAH DATA BARANG");
        System.out.print("Masukkan Kode Barang yang akan diubah: ");
        String kode = scanner.nextLine().trim();

        String selectSql = "SELECT * FROM barang WHERE kode = ?";
        try (Connection conn = getConnection()) {
            int id, hargaLama, stokLama;
            String namaLama;

            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setString(1, kode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("\nData dengan kode '" + kode + "' tidak ditemukan.");
                        pause();
                        return;
                    }
                    id = rs.getInt("id");
                    namaLama = rs.getString("nama_barang");
                    hargaLama = rs.getInt("harga");
                    stokLama = rs.getInt("stok");
                }
            }

            System.out.println("\nData ditemukan -> " + kode + " | " + namaLama + " | " + hargaLama + " | " + stokLama);
            System.out.println("(Kosongkan input jika tidak ingin mengubah nilai tersebut)\n");

            System.out.print("Nama Barang [" + namaLama + "] : ");
            String namaInput = scanner.nextLine().trim();
            System.out.print("Harga [" + hargaLama + "]       : ");
            String hargaInput = scanner.nextLine().trim();
            System.out.print("Stok [" + stokLama + "]         : ");
            String stokInput = scanner.nextLine().trim();

            String namaBaru = namaInput.isEmpty() ? namaLama : namaInput;
            int hargaBaru, stokBaru;
            try {
                hargaBaru = hargaInput.isEmpty() ? hargaLama : Integer.parseInt(hargaInput);
                stokBaru = stokInput.isEmpty() ? stokLama : Integer.parseInt(stokInput);
            } catch (NumberFormatException e) {
                System.out.println("\nHarga dan Stok harus berupa angka! Perubahan dibatalkan.");
                pause();
                return;
            }

            String updateSql = "UPDATE barang SET nama_barang = ?, harga = ?, stok = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, namaBaru);
                ps.setInt(2, hargaBaru);
                ps.setInt(3, stokBaru);
                ps.setInt(4, id);
                ps.executeUpdate();
            }
            System.out.println("\nData dengan kode '" + kode + "' berhasil diperbarui.");
        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        }
        pause();
    }

    private static void hapusData() {
        tampilkanHeader("HAPUS DATA BARANG");
        System.out.print("Masukkan Kode Barang yang akan dihapus: ");
        String kode = scanner.nextLine().trim();

        String selectSql = "SELECT * FROM barang WHERE kode = ?";
        try (Connection conn = getConnection()) {
            int id;
            String nama;

            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setString(1, kode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("\nData dengan kode '" + kode + "' tidak ditemukan.");
                        pause();
                        return;
                    }
                    id = rs.getInt("id");
                    nama = rs.getString("nama_barang");
                }
            }

            System.out.print("Yakin ingin menghapus '" + nama + "' (" + kode + ")? (y/n): ");
            String konfirmasi = scanner.nextLine().trim().toLowerCase();

            if (konfirmasi.equals("y")) {
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM barang WHERE id = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                System.out.println("\nData '" + nama + "' berhasil dihapus.");
            } else {
                System.out.println("\nPenghapusan dibatalkan.");
            }
        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        }
        pause();
    }
}
