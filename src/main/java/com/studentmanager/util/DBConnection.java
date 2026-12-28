package com.studentmanager.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Quản lý kết nối CSDL qua JDBC.
 * <p>
 * Thứ tự đọc cấu hình:
 * <ol>
 *   <li>File {@code db.properties} trong thư mục đang chạy chương trình (cạnh file .jar).</li>
 *   <li>File {@code db.properties} đóng gói trong classpath (src/main/resources).</li>
 * </ol>
 * Mỗi lần gọi {@link #getConnection()} trả về một kết nối mới; nơi gọi phải đóng
 * kết nối bằng try-with-resources.
 */
public final class DBConnection {

    private static final String CONFIG_FILE = "db.properties";
    private static final Properties CONFIG = loadConfig();

    private DBConnection() {
    }

    private static Properties loadConfig() {
        Properties props = new Properties();
        Path external = Paths.get(CONFIG_FILE);
        try {
            if (Files.exists(external)) {
                try (InputStream in = new FileInputStream(external.toFile())) {
                    props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                }
            } else {
                try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
                    if (in != null) {
                        props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Không đọc được file cấu hình " + CONFIG_FILE + ": " + e.getMessage());
        }
        return props;
    }

    /** Mở một kết nối mới tới CSDL. */
    public static Connection getConnection() throws SQLException {
        String url = CONFIG.getProperty("db.url");
        if (url == null || url.isBlank()) {
            throw new SQLException("Chưa cấu hình db.url trong file " + CONFIG_FILE, "08001");
        }
        // Tài khoản và mật khẩu lấy từ db.properties, không ghi cứng trong code
        return DriverManager.getConnection(url,
                CONFIG.getProperty("db.user", ""),
                CONFIG.getProperty("db.password", ""));
    }

    /** Kiểm tra nhanh xem có kết nối được CSDL hay không. */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn.isValid(3);
        } catch (SQLException e) {
            return false;
        }
    }
}
