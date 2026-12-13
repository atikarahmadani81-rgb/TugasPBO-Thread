import java.sql.*;

public class Koneksi {
    private static final String URL =
            "jdbc:mysql://localhost:3306/gadgetinstore?useSSL=false&serverTimezone=Asia/Makassar";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // bawaan XAMPP kosong

    public static Connection buka() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}