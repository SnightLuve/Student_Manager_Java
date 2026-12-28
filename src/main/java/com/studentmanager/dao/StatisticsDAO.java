package com.studentmanager.dao;

import com.studentmanager.model.SemesterGpa;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất số liệu thống kê, chỉ đọc. */
public class StatisticsDAO {

    public List<SemesterGpa> search(String keyword) throws SQLException {
        String sql = """
                SELECT student_id, full_name, class_id, semester_name, total_credits, failed_credits, gpa
                FROM vw_semester_gpa
                WHERE student_id LIKE ? OR full_name LIKE ? OR class_id LIKE ?
                ORDER BY semester_id DESC, gpa DESC""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String pattern = DaoUtil.contains(keyword);
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
            ps.setNString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                List<SemesterGpa> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new SemesterGpa(rs.getString("student_id"), rs.getString("full_name"),
                            rs.getString("class_id"), rs.getString("semester_name"), rs.getInt("total_credits"),
                            rs.getInt("failed_credits"), rs.getBigDecimal("gpa")));
                }
                return list;
            }
        }
    }

    // TODO(Huy) 6.1, 6.2: tổng số sinh viên, tỷ lệ đạt, điểm trung bình theo lớp, phân bố điểm chữ
    // TODO(Sơn) 6.3: sinh viên bị cảnh báo (gpa dưới 0,8 ở học kỳ đầu hoặc dưới 1,0 ở các kỳ sau)
}
