package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL =
            "jdbc:mysql://localhost:3306/lost_media_archive?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER =
            System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASS =
            System.getenv().getOrDefault("DB_PASS", "Mdandi!.Apriliyadin#");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver MySQL JDBC tidak ditemukan: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Koneksi ke database lost_media_archive BERHASIL!");
            }
        } catch (SQLException e) {
            System.out.println("Koneksi GAGAL: " + e.getMessage());
        }
    }
}