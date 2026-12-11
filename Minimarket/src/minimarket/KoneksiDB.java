
package minimarket;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiDB {

    private static final String URL =
        "jdbc:mysql://localhost:3306/db_minimarket?useSSL=false&serverTimezone=Asia/Jakarta";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() {

        try {
            return DriverManager.getConnection(
                URL, USER, PASSWORD
            );

        } catch (SQLException e) {

            System.out.println(
                "Koneksi database gagal: " + e.getMessage()
            );

            return null;
        }
    }
}
