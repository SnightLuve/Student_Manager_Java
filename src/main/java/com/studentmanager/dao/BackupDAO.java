package com.studentmanager.dao;

import com.studentmanager.model.Backup;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Sao lưu và phục hồi CSDL bằng lệnh BACKUP, RESTORE của SQL Server.
 *
 * <p>File .bak do chính SQL Server ghi, nên nằm ở thư mục sao lưu mặc định của SQL Server.
 * Đó là nơi dịch vụ SQL Server chắc chắn có quyền ghi, còn thư mục của người dùng thì thường không.
 */
public class BackupDAO {

    /** Mã SQL Server dành cho lỗi tự đặt. MessageUtil hiện nguyên văn thông báo của lỗi này. */
    private static final int CUSTOM_ERROR = 50000;
    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    /** Các bản sao lưu của CSDL này mà file vẫn còn, mới nhất trước. */
    public List<Backup> findAll() throws SQLException {
        String sql = """
                SELECT s.backup_set_uuid, s.backup_finish_date, f.physical_device_name, s.backup_size, s.description
                FROM msdb.dbo.backupset s
                JOIN msdb.dbo.backupmediafamily f ON f.media_set_id = s.media_set_id
                CROSS APPLY sys.dm_os_file_exists(f.physical_device_name) e
                WHERE s.database_name = DB_NAME() AND s.type = 'D' AND e.file_exists = 1
                ORDER BY s.backup_set_id DESC""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Backup> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new Backup(rs.getString("backup_set_uuid"),
                        rs.getObject("backup_finish_date", LocalDateTime.class),
                        rs.getString("physical_device_name"), rs.getLong("backup_size"), rs.getString("description")));
            }
            return list;
        }
    }

    /**
     * Sao lưu toàn bộ CSDL ra một file mới có tên theo thời gian.
     *
     * @return tên file
     */
    public String backup(String note) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            return backup(con, note);
        }
    }

    private String backup(Connection con, String note) throws SQLException {
        String database = con.getCatalog();
        // Chỉ ghi tên file, SQL Server tự đặt vào thư mục sao lưu mặc định
        String file = database + "_" + LocalDateTime.now().format(FILE_TIME) + ".bak";
        try (PreparedStatement ps = con.prepareStatement(
                "BACKUP DATABASE " + quote(database) + " TO DISK = ? WITH INIT, COPY_ONLY, CHECKSUM, DESCRIPTION = ?")) {
            ps.setNString(1, file);
            ps.setNString(2, note);
            run(ps);
        }
        return file;
    }

    /**
     * Đưa CSDL về đúng trạng thái của bản sao lưu. Dữ liệu hiện tại được sao lưu trước, để còn quay lại được.
     */
    public void restore(Backup backup) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            String database = quote(con.getCatalog());
            // Kiểm tra file trước khi đụng đến CSDL
            int position = findPosition(con, backup);
            try (PreparedStatement ps = con.prepareStatement("RESTORE VERIFYONLY FROM DISK = ? WITH FILE = ?")) {
                ps.setNString(1, backup.path());
                ps.setInt(2, position);
                run(ps);
            }
            backup(con, "Tự động, trước khi phục hồi");

            con.setCatalog("master");   // không thể phục hồi CSDL mà kết nối này đang dùng
            try (Statement st = con.createStatement();
                 PreparedStatement ps = con.prepareStatement(
                         "RESTORE DATABASE " + database + " FROM DISK = ? WITH FILE = ?, REPLACE")) {
                // Ngắt mọi kết nối khác, vì RESTORE cần CSDL không có ai dùng
                st.execute("ALTER DATABASE " + database + " SET OFFLINE WITH ROLLBACK IMMEDIATE");
                try {
                    ps.setNString(1, backup.path());
                    ps.setInt(2, position);
                    run(ps);
                } catch (SQLException e) {
                    bringOnline(st, database, e);
                    throw e;
                }
            }
        }
    }

    /**
     * Vị trí của bản sao lưu trong file, tính từ 1. Không chỉ rõ vị trí thì RESTORE luôn lấy bản đầu tiên.
     * Đọc từ chính file đó, vì file có thể đã bị ghi đè sau khi được ghi vào lịch sử sao lưu.
     */
    private static int findPosition(Connection con, Backup backup) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("RESTORE HEADERONLY FROM DISK = ?")) {
            ps.setNString(1, backup.path());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (backup.id().equals(rs.getString("BackupSetGUID"))) {
                        return rs.getInt("Position");
                    }
                }
            }
        }
        throw new SQLException("File sao lưu này đã bị ghi đè bằng bản khác nên không còn bản đã chọn.", null, CUSTOM_ERROR);
    }

    /** Phục hồi bị lỗi thì mở lại CSDL cũ. Nếu cũng không mở được thì ghi kèm vào lỗi ban đầu. */
    private static void bringOnline(Statement st, String database, SQLException cause) {
        try {
            st.execute("ALTER DATABASE " + database + " SET ONLINE");
        } catch (SQLException e) {
            cause.addSuppressed(e);
        }
    }

    /** BACKUP và RESTORE trả về nhiều thông báo, phải đọc hết thì mới nhận được lỗi nằm ở phía sau. */
    private static void run(PreparedStatement ps) throws SQLException {
        boolean hasResultSet = ps.execute();
        while (hasResultSet || ps.getUpdateCount() != -1) {
            hasResultSet = ps.getMoreResults();
        }
    }

    /** Tên CSDL không truyền được bằng tham số trong ALTER DATABASE, nên phải bọc trong [ ]. */
    private static String quote(String name) {
        return "[" + name.replace("]", "]]") + "]";
    }
}
