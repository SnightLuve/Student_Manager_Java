package com.studentmanager.dao;

import com.studentmanager.model.ActivityLog;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng activity_logs. */
public class ActivityLogDAO {

    public List<ActivityLog> search(String keyword) throws SQLException {
        String sql = """
                SELECT TOP 500 l.log_id, u.username, l.action, l.table_name, l.record_id, l.created_at
                FROM activity_logs l JOIN users u ON u.user_id = l.user_id
                WHERE u.username LIKE ? OR l.action LIKE ?
                ORDER BY l.log_id DESC""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String pattern = DaoUtil.contains(keyword);
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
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

    // TODO(Sơn) 1.4: insert(userId, action, tableName, recordId), gọi sau khi đăng nhập, thêm, sửa, xóa
}
