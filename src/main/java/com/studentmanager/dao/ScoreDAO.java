package com.studentmanager.dao;

import com.studentmanager.model.Score;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng scores. Điểm tổng kết và điểm chữ đọc từ view vw_score_details. */
public class ScoreDAO {

    public List<Score> search(String keyword) throws SQLException {
        String sql = """
                SELECT student_id, full_name, class_id, subject_id, subject_name, credits, semester_id, semester_name,
                       attendance_score, midterm_score, final_score, total_score, letter_grade
                FROM vw_score_details
                WHERE student_id LIKE ? OR full_name LIKE ? OR subject_name LIKE ?
                ORDER BY semester_id DESC, student_id, subject_id""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String pattern = DaoUtil.contains(keyword);
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
            ps.setNString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                List<Score> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new Score(rs.getString("student_id"), rs.getString("full_name"), rs.getString("class_id"),
                            rs.getString("subject_id"), rs.getString("subject_name"), rs.getInt("credits"),
                            rs.getString("semester_id"), rs.getString("semester_name"),
                            rs.getBigDecimal("attendance_score"), rs.getBigDecimal("midterm_score"),
                            rs.getBigDecimal("final_score"), rs.getBigDecimal("total_score"),
                            rs.getString("letter_grade")));
                }
                return list;
            }
        }
    }

    // TODO(Sơn) 5.1: insert, update, delete trên bảng scores (khóa gồm 3 cột)
    // TODO(Sơn) 5.3: thêm điều kiện lọc theo lớp, môn, học kỳ
}
