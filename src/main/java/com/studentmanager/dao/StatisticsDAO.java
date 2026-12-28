package com.studentmanager.dao;

import com.studentmanager.model.ChartItem;
import com.studentmanager.model.ScoreGroup;
import com.studentmanager.model.SemesterGpa;
import com.studentmanager.model.StatisticsSummary;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất số liệu thống kê, chỉ đọc. */
public class StatisticsDAO {

    /**
     * Số liệu tổng quan. Tham số null nghĩa là không lọc.
     * Học kỳ chỉ ảnh hưởng đến kết quả môn, không ảnh hưởng đến số sinh viên và số lớp.
     */
    public StatisticsSummary summary(String semesterId, String facultyId) throws SQLException {
        String sql = """
                SELECT st.studying, st.students, cl.classes, cl.faculties, r.results, r.passed, r.average_score
                FROM (SELECT CAST(? AS VARCHAR(10)) AS semester_id, CAST(? AS VARCHAR(10)) AS faculty_id) f
                CROSS APPLY (SELECT COUNT(*) AS students,
                                    COUNT(CASE WHEN s.status = 'STUDYING' THEN 1 END) AS studying
                             FROM students s
                             JOIN classes c ON c.class_id = s.class_id
                             WHERE c.faculty_id = COALESCE(f.faculty_id, c.faculty_id)) st
                CROSS APPLY (SELECT COUNT(*) AS classes, COUNT(DISTINCT c.faculty_id) AS faculties
                             FROM classes c
                             WHERE c.faculty_id = COALESCE(f.faculty_id, c.faculty_id)) cl
                CROSS APPLY (SELECT COUNT(*) AS results,
                                    COUNT(CASE WHEN d.grade_point > 0 THEN 1 END) AS passed,
                                    AVG(d.total_score) AS average_score
                             FROM vw_score_details d
                             WHERE d.total_score IS NOT NULL
                               AND d.semester_id = COALESCE(f.semester_id, d.semester_id)
                               AND d.faculty_id = COALESCE(f.faculty_id, d.faculty_id)) r""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, semesterId);
            ps.setString(2, facultyId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();   // luôn có đúng một dòng
                return new StatisticsSummary(rs.getInt("studying"), rs.getInt("students"), rs.getInt("classes"),
                        rs.getInt("faculties"), rs.getInt("results"), rs.getInt("passed"),
                        rs.getBigDecimal("average_score"));
            }
        }
    }

    /** Điểm trung bình học kỳ của từng sinh viên. Tham số null nghĩa là không lọc. */
    public List<SemesterGpa> search(String keyword, String semesterId, String facultyId) throws SQLException {
        String sql = """
                SELECT student_id, full_name, class_id, semester_name, total_credits, failed_credits, gpa
                FROM vw_semester_gpa
                WHERE (student_id LIKE ? OR full_name LIKE ? OR class_id LIKE ?)
                  AND semester_id = COALESCE(?, semester_id)
                  AND faculty_id = COALESCE(?, faculty_id)
                ORDER BY semester_id DESC, gpa DESC""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String pattern = DaoUtil.contains(keyword);
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
            ps.setNString(3, pattern);
            ps.setString(4, semesterId);
            ps.setString(5, facultyId);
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

    /** Điểm tổng kết trung bình của từng lớp, môn hoặc học kỳ. Nhóm chưa có kết quả thì không có trong danh sách. */
    public List<ChartItem> averages(ScoreGroup group, String semesterId, String facultyId) throws SQLException {
        // Tên cột lấy từ danh sách cố định ở đây, không lấy từ người dùng, nên ghép vào SQL vẫn an toàn
        String columns = switch (group) {
            case CLASS -> "d.class_id, c.class_name";
            case SUBJECT -> "d.subject_id, d.subject_name";
            case SEMESTER -> "d.semester_id, d.semester_name";
        };
        String sql = """
                SELECT %1$s, COUNT(*), CAST(AVG(d.total_score) AS DECIMAL(4,2))
                FROM vw_score_details d
                JOIN classes c ON c.class_id = d.class_id
                WHERE d.total_score IS NOT NULL
                  AND d.semester_id = COALESCE(?, d.semester_id)
                  AND d.faculty_id = COALESCE(?, d.faculty_id)
                GROUP BY %1$s
                ORDER BY 1""".formatted(columns);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, semesterId);
            ps.setString(2, facultyId);
            try (ResultSet rs = ps.executeQuery()) {
                List<ChartItem> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new ChartItem(rs.getString(1),
                            rs.getString(2) + " (" + rs.getInt(3) + " kết quả)", rs.getBigDecimal(4)));
                }
                return list;
            }
        }
    }

    /** Số kết quả của từng điểm chữ, luôn đủ 5 dòng A, B, C, D, F kể cả khi bằng 0. */
    public List<ChartItem> letterGrades(String semesterId, String facultyId) throws SQLException {
        String sql = """
                SELECT g.letter, COUNT(d.letter_grade)
                FROM (VALUES ('A'), ('B'), ('C'), ('D'), ('F')) g (letter)
                LEFT JOIN vw_score_details d ON d.letter_grade = g.letter
                      AND d.semester_id = COALESCE(?, d.semester_id)
                      AND d.faculty_id = COALESCE(?, d.faculty_id)
                GROUP BY g.letter
                ORDER BY g.letter""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, semesterId);
            ps.setString(2, facultyId);
            try (ResultSet rs = ps.executeQuery()) {
                List<ChartItem> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new ChartItem(rs.getString(1), "Điểm " + rs.getString(1), rs.getBigDecimal(2)));
                }
                return list;
            }
        }
    }

    // TODO(Sơn) 6.3: sinh viên bị cảnh báo (gpa dưới 0,8 ở học kỳ đầu hoặc dưới 1,0 ở các kỳ sau)
}
