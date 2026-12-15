package qlsv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kết nối tới cơ sở dữ liệu MySQL.
 * >>> Nếu MySQL của bạn đặt mật khẩu cho tài khoản root thì sửa PASSWORD bên dưới. <<<
 */
public class DBConnect {
    private static final String URL = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/QLSinhVien?useUnicode=true&characterEncoding=UTF-8");
    private static final String USER = System.getProperty("db.user", "root");
    private static final String PASSWORD = System.getProperty("db.password", "");   // <-- mật khẩu MySQL của bạn

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
