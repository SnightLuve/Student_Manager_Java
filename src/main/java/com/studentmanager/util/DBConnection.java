package com.studentmanager.util;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Mở kết nối JDBC tới SQL Server theo file db.properties.
 * Nơi gọi phải đóng kết nối bằng try-with-resources.
 */
public final class DBConnection {

    private static final String FILE_NAME = "db.properties";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Properties config = loadConfig();
        return DriverManager.getConnection(
                config.getProperty("db.url", ""),
                config.getProperty("db.user", ""),
                config.getProperty("db.password", ""));
    }

    /** Đọc lại file ở mỗi lần kết nối, nên sửa cấu hình xong không cần mở lại chương trình. */
    private static Properties loadConfig() throws SQLException {
        Path file = findConfigFile();
        if (file == null) {
            throw new ConfigException("Không tìm thấy file db.properties.\n"
                    + "Hãy chép db.properties.example thành db.properties rồi điền mật khẩu SQL Server.");
        }
        Properties config = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            config.load(in);
        } catch (IOException e) {
            throw new ConfigException("Không đọc được file " + file.toAbsolutePath());
        }
        if (config.getProperty("db.url", "").isBlank()) {
            throw new ConfigException("File db.properties thiếu dòng db.url.");
        }
        return config;
    }

    /** Tìm ở thư mục đang chạy trước, sau đó ở thư mục chứa file .jar. */
    private static Path findConfigFile() {
        Path inWorkingDir = Path.of(FILE_NAME);
        if (Files.isRegularFile(inWorkingDir)) {
            return inWorkingDir;
        }
        try {
            Path code = Path.of(DBConnection.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path besideJar = code.resolveSibling(FILE_NAME);
            return Files.isRegularFile(besideJar) ? besideJar : null;
        } catch (URISyntaxException e) {
            return null;
        }
    }

    /** Lỗi cấu hình, thông báo đã viết sẵn cho người dùng. */
    public static final class ConfigException extends SQLException {
        ConfigException(String message) {
            super(message);
        }
    }
}
