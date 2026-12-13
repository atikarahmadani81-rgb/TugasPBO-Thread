import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TesKoneksi {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/gadgetinstore?useSSL=false&serverTimezone=Asia/Makassar";
        String user = "root";
        String password = "";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Koneksi ke database berhasil!");
            }
        } catch (SQLException e) {
            System.out.println("Gagal terhubung: " + e.getMessage());
        }
    }
}