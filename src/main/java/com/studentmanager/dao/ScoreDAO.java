package com.studentmanager.dao;

import com.studentmanager.model.Score;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng scores. */
public class ScoreDAO {

    public List<Score> findAll() throws SQLException {
        String sql = "SELECT sc.student_id, st.full_name, sc.subject_id, su.subject_name, sc.semester, sc.score "
                + "FROM scores sc "
                + "JOIN students st ON sc.student_id = st.student_id "
                + "JOIN subjects su ON sc.subject_id = su.subject_id "
                + "ORDER BY sc.semester, sc.student_id, sc.subject_id";
        List<Score> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Score s = new Score();
                s.setStudentId(rs.getString("student_id"));
                s.setStudentName(rs.getString("full_name"));
                s.setSubjectId(rs.getString("subject_id"));
                s.setSubjectName(rs.getString("subject_name"));
                s.setSemester(rs.getString("semester"));
                s.setScore(rs.getBigDecimal("score"));
                list.add(s);
            }
        }
        return list;
    }

    // TODO: search(studentId, subjectId, semester), insert, update, delete.
    // TODO (thống kê): điểm trung bình theo lớp / môn / học kỳ (dùng AVG, GROUP BY).
}
