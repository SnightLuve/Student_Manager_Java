package com.studentmanager.dao;

import com.studentmanager.model.Score;
import com.studentmanager.model.Transcript;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Truy xuất bảng scores. Điểm tổng kết và điểm chữ đọc từ view vw_score_details. */
public class ScoreDAO {

    private static final String COLUMNS = """
            d.student_id, d.full_name, d.class_id, d.subject_id, d.subject_name, d.credits, d.semester_id,
            d.semester_name, d.attendance_score, d.midterm_score, d.final_score, d.total_score,
            d.letter_grade, d.grade_point""";

    /**
     * Tìm điểm thỏa đồng thời từ khóa và các điều kiện lọc. Tham số null nghĩa là không lọc theo điều kiện đó.
     */
    public List<Score> search(String keyword, String classId, String subjectId, String semesterId)
            throws SQLException {
        String sql = """
                SELECT %s
                FROM vw_score_details d
                WHERE CONCAT_WS(CHAR(10), d.student_id, d.full_name, d.subject_id, d.subject_name) COLLATE %s LIKE ?
                  AND d.class_id = COALESCE(?, d.class_id)
                  AND d.subject_id = COALESCE(?, d.subject_id)
                  AND d.semester_id = COALESCE(?, d.semester_id)
                ORDER BY d.semester_id DESC, d.student_id, d.subject_id"""
                .formatted(COLUMNS, DaoUtil.collation(keyword));
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, DaoUtil.contains(keyword));
            ps.setString(2, classId);
            ps.setString(3, subjectId);
            ps.setString(4, semesterId);
            return readAll(ps);
        }
    }

    /** Điểm của đúng một sinh viên, học kỳ mới trước. semesterId null nghĩa là mọi học kỳ. */
    public List<Score> searchByStudent(String studentId, String keyword, String semesterId) throws SQLException {
        String sql = """
                SELECT %s
                FROM vw_score_details d
                JOIN semesters se ON se.semester_id = d.semester_id
                WHERE d.student_id = ?
                  AND CONCAT_WS(CHAR(10), d.subject_id, d.subject_name) COLLATE %s LIKE ?
                  AND d.semester_id = COALESCE(?, d.semester_id)
                ORDER BY se.start_date DESC, d.semester_id, d.subject_id"""
                .formatted(COLUMNS, DaoUtil.collation(keyword));
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setNString(2, DaoUtil.contains(keyword));
            ps.setString(3, semesterId);
            return readAll(ps);
        }
    }

    private static List<Score> readAll(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            List<Score> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new Score(rs.getString("student_id"), rs.getString("full_name"), rs.getString("class_id"),
                        rs.getString("subject_id"), rs.getString("subject_name"), rs.getInt("credits"),
                        rs.getString("semester_id"), rs.getString("semester_name"),
                        rs.getBigDecimal("attendance_score"), rs.getBigDecimal("midterm_score"),
                        rs.getBigDecimal("final_score"), rs.getBigDecimal("total_score"),
                        rs.getString("letter_grade"), rs.getObject("grade_point", Integer.class)));
            }
            return list;
        }
    }

    /** Sinh viên đã có điểm môn này trong học kỳ này thì SQL Server báo lỗi 2627. */
    public void insert(Score score) throws SQLException {
        String sql = """
                INSERT INTO scores (attendance_score, midterm_score, final_score, student_id, subject_id, semester_id)
                VALUES (?, ?, ?, ?, ?, ?)""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setParameters(ps, score);
            ps.executeUpdate();
        }
    }

    /** Chỉ sửa ba điểm thành phần, vì ba cột còn lại là khóa chính. @return false nếu không còn dòng điểm này */
    public boolean update(Score score) throws SQLException {
        String sql = """
                UPDATE scores SET attendance_score = ?, midterm_score = ?, final_score = ?
                WHERE student_id = ? AND subject_id = ? AND semester_id = ?""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setParameters(ps, score);
            return ps.executeUpdate() > 0;
        }
    }

    /** Thứ tự tham số giống nhau ở insert và update. Điểm chưa có thì ghi NULL. */
    private void setParameters(PreparedStatement ps, Score s) throws SQLException {
        ps.setBigDecimal(1, s.attendanceScore());
        ps.setBigDecimal(2, s.midtermScore());
        ps.setBigDecimal(3, s.finalScore());
        ps.setString(4, s.studentId());
        ps.setString(5, s.subjectId());
        ps.setString(6, s.semesterId());
    }

    /** @return false nếu không còn dòng điểm này */
    public boolean delete(Score score) throws SQLException {
        String sql = "DELETE FROM scores WHERE student_id = ? AND subject_id = ? AND semester_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, score.studentId());
            ps.setString(2, score.subjectId());
            ps.setString(3, score.semesterId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Dữ liệu để in phiếu điểm.
     *
     * @param semesterId null thì lấy mọi học kỳ
     * @return rỗng nếu không còn sinh viên này
     */
    public Optional<Transcript> findTranscript(String studentId, String semesterId) throws SQLException {
        String studentSql = """
                SELECT s.full_name, s.date_of_birth, c.class_id, c.class_name, f.faculty_name
                FROM students s
                JOIN classes c ON c.class_id = s.class_id
                JOIN faculties f ON f.faculty_id = c.faculty_id
                WHERE s.student_id = ?""";
        String scoreSql = """
                SELECT %s
                FROM vw_score_details d
                JOIN semesters se ON se.semester_id = d.semester_id
                WHERE d.student_id = ? AND d.semester_id = COALESCE(?, d.semester_id)
                ORDER BY se.start_date, d.semester_id, d.subject_id""".formatted(COLUMNS);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement studentPs = con.prepareStatement(studentSql);
             PreparedStatement scorePs = con.prepareStatement(scoreSql)) {
            scorePs.setString(1, studentId);
            scorePs.setString(2, semesterId);
            List<Score> scores = readAll(scorePs);
            studentPs.setString(1, studentId);
            try (ResultSet rs = studentPs.executeQuery()) {
                return !rs.next() ? Optional.empty() : Optional.of(new Transcript(studentId,
                        rs.getString("full_name"), rs.getObject("date_of_birth", LocalDate.class),
                        rs.getString("class_id"), rs.getString("class_name"), rs.getString("faculty_name"), scores));
            }
        }
    }
}
