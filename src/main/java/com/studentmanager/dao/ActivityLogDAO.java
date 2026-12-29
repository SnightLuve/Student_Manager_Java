package com.studentmanager.dao;

import com.studentmanager.model.ActivityLog;
import com.studentmanager.model.LogAction;
import com.studentmanager.model.LogPeriod;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng activity_logs. Nhật ký chỉ được thêm và xem, không sửa, không xóa. */
public class ActivityLogDAO {

    /** Số dòng nhiều nhất mỗi lần xem, để bảng luôn tải nhanh khi nhật ký dài dần. */
    public static final int MAX_ROWS = 500;

    private static final int MAX_RECORD_ID = 60;   // trùng với cột record_id

    /** Các thao tác mới nhất thỏa mọi điều kiện. Tham số null nghĩa là không lọc theo điều kiện đó. */
    public List<ActivityLog> search(String keyword, Integer userId, LogAction action, LogPeriod period)
            throws SQLException {
        String sql = """
                SELECT TOP %d l.log_id, u.username, l.action, l.table_name, l.record_id, l.created_at
                FROM activity_logs l JOIN users u ON u.user_id = l.user_id
                WHERE CONCAT_WS(CHAR(10), u.username, u.full_name, l.record_id) COLLATE %s LIKE ?
                  AND l.user_id = COALESCE(?, l.user_id)
                  AND l.action = COALESCE(?, l.action)
                  AND l.created_at >= COALESCE(DATEADD(DAY, -CAST(? AS INT), CAST(SYSDATETIME() AS DATE)), l.created_at)
                ORDER BY l.log_id DESC""".formatted(MAX_ROWS, DaoUtil.collation(keyword));
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, DaoUtil.contains(keyword));
            ps.setObject(2, userId, Types.INTEGER);
            ps.setString(3, action == null ? null : action.name());
            ps.setObject(4, period == null ? null : period.daysBack(), Types.INTEGER);
            try (ResultSet rs = ps.executeQuery()) {
                List<ActivityLog> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new ActivityLog(rs.getLong("log_id"), rs.getString("username"), rs.getString("action"),
                            rs.getString("table_name"), rs.getString("record_id"),
                            rs.getObject("created_at", LocalDateTime.class)));
                }
                return list;
            }
        }
    }

    /**
     * Ghi một thao tác. Thời gian do SQL Server điền, nên không phụ thuộc đồng hồ của từng máy.
     *
     * @param tableName bảng bị tác động, null nếu không có (ví dụ đăng nhập)
     * @param recordId khóa của bản ghi, dài quá thì cắt bớt
     */
    public void insert(int userId, LogAction action, String tableName, String recordId) throws SQLException {
        String sql = "INSERT INTO activity_logs (user_id, action, table_name, record_id) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, action.name());
            ps.setString(3, tableName);
            ps.setString(4, recordId == null || recordId.length() <= MAX_RECORD_ID
                    ? recordId : recordId.substring(0, MAX_RECORD_ID));
            ps.executeUpdate();
        }
    }
}
