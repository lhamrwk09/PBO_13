import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

public class TokoRetail {
    static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    static final String DB_URL = "jdbc:mysql://localhost/toko_retail";
    static final String USER = "root";
    static final String PASS = "";     

    static Connection con;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            Class.forName(JDBC_DRIVER);
            con = DriverManager.getConnection(DB_URL, USER, PASS);

            int pilihan;
            do {
                System.out.println("\n==================================");
                System.out.println("        MENU TOKO RETAIL");
                System.out.println("==================================");
                System.out.println("1. Tampil Semua Data");
                System.out.println("2. Tambah Data");
                System.out.println("3. Cari Data");
                System.out.println("4. Ubah Data");
                System.out.println("5. Hapus Data");
                System.out.println("0. Keluar");
                System.out.println("==================================");
                System.out.print("Pilihan : ");
                
                pilihan = Integer.parseInt(sc.nextLine());

                switch (pilihan) {
                    case 1:
                        tampilData();
                        break;
                    case 2:
                        tambahData();
                        break;
                    case 3:
                        cariData();
                        break;
                    case 4:
                        ubahData();
                        break;
                    case 5:
                        hapusData();
                        break;
                    case 0:
                        System.out.println("Keluar dari program...");
                        break;
                    default:
                        System.out.println("Pilihan tidak valid!");
                }
            } while (pilihan != 0);

            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void tampilData() {
        try {
            String query = "SELECT * FROM tbl_barang";
            Statement state = con.createStatement();
            ResultSet rs = state.executeQuery(query);

            System.out.println("\n-------------------------------------------------------------");
            System.out.println("                  DAFTAR BARANG TOKO RETAIL");
            System.out.println("-------------------------------------------------------------");
            System.out.printf("| %-3s | %-10s | %-20s | %-7s | %-4s |\n", "#", "Kode", "Nama Barang", "Harga", "Stok");
            System.out.println("-------------------------------------------------------------");

            int nomor = 0;
            while (rs.next()) {
                nomor++;
                System.out.printf("| %-3d | %-10s | %-20s | %-7d | %-4d |\n", 
                    nomor, 
                    rs.getString("kode_barang"), 
                    rs.getString("nama_barang"), 
                    rs.getInt("harga_barang"), 
                    rs.getInt("stok_barang"));
            }
            System.out.println("-------------------------------------------------------------");
            System.out.println("Total: " + nomor + " barang\n");
            
            rs.close();
            state.close();
        } catch (Exception e) {
            System.out.println("Gagal menampilkan data: " + e.getMessage());
        }
    }

    static void tambahData() {
        try {
            System.out.print("\nKode Barang: ");
            String kode = sc.nextLine();
            System.out.print("Nama Barang: ");
            String nama = sc.nextLine();
            System.out.print("Harga Barang: ");
            int harga = Integer.parseInt(sc.nextLine());
            System.out.print("Stok Barang: ");
            int stok = Integer.parseInt(sc.nextLine());

            String query = "INSERT INTO tbl_barang VALUES (?,?,?,?)"; // [cite: 604]
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setInt(3, harga);
            ps.setInt(4, stok);
            
            if (ps.executeUpdate() > 0) {
                System.out.println("Proses Berhasil: Data berhasil ditambahkan.");
            } else {
                System.out.println("Proses Gagal.");
            }
        } catch (Exception e) {
            System.out.println("Gagal menambah data: " + e.getMessage());
        }
    }

    static void cariData() {
        try {
            System.out.print("\nCari kode atau nama barang: ");
            String keyword = sc.nextLine();

            String query = "SELECT * FROM tbl_barang WHERE nama_barang LIKE ? OR kode_barang LIKE ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();

            System.out.println("\n--- Hasil Pencarian ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("Kode Barang : " + rs.getString("kode_barang"));
                System.out.println("Nama Barang : " + rs.getString("nama_barang"));
                System.out.println("Harga       : " + rs.getInt("harga_barang"));
                System.out.println("Stok        : " + rs.getInt("stok_barang"));
                System.out.println("-----------------------");
            }
            if (!found) {
                System.out.println("Data Tidak ditemukan.");
            }
        } catch (Exception e) {
            System.out.println("Gagal mencari data: " + e.getMessage());
        }
    }

    static void ubahData() {
        try {
            System.out.print("\nMasukkan Kode Barang yang akan diubah: ");
            String kode = sc.nextLine();

            System.out.print("Nama Barang Baru: ");
            String nama = sc.nextLine();
            System.out.print("Harga Barang Baru: ");
            int harga = Integer.parseInt(sc.nextLine());
            System.out.print("Stok Barang Baru: ");
            int stok = Integer.parseInt(sc.nextLine());

            String query = "UPDATE tbl_barang SET nama_barang=?, harga_barang=?, stok_barang=? WHERE kode_barang=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, nama);
            ps.setInt(2, harga);
            ps.setInt(3, stok);
            ps.setString(4, kode);

            if (ps.executeUpdate() > 0) {
                System.out.println("Proses Berhasil: Data berhasil diubah.");
            } else {
                System.out.println("Data Tidak ditemukan atau gagal diubah.");
            }
        } catch (Exception e) {
            System.out.println("Gagal mengubah data: " + e.getMessage());
        }
    }

    static void hapusData() {
        try {
            System.out.print("\nIsikan Kode Barang yang akan dihapus: ");
            String kode = sc.nextLine();

            String query = "DELETE FROM tbl_barang WHERE kode_barang = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, kode);

            if (ps.executeUpdate() > 0) {
                System.out.println("Proses Berhasil: Data berhasil dihapus.");
            } else {
                System.out.println("Data Tidak ditemukan.");
            }
        } catch (Exception e) {
            System.out.println("Gagal menghapus data: " + e.getMessage());
        }
    }
}
