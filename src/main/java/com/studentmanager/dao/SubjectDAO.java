package com.studentmanager.dao;

import com.studentmanager.model.Subject;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng subjects. */
public class SubjectDAO {

    public List<Subject> search(String keyword) throws SQLException {
        String sql = """
                SELECT subject_id, subject_name, credits, attendance_weight, midterm_weight
                FROM subjects
                WHERE CONCAT_WS(CHAR(10), subject_id, subject_name) COLLATE %s LIKE ?
                ORDER BY subject_id""".formatted(DaoUtil.collation(keyword));
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, DaoUtil.contains(keyword));
            try (ResultSet rs = ps.executeQuery()) {
                List<Subject> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new Subject(rs.getString("subject_id"), rs.getString("subject_name"), rs.getInt("credits"),
                            rs.getInt("attendance_weight"), rs.getInt("midterm_weight")));
                }
                return list;
            }
        }
    }

    public void insert(Subject subject) throws SQLException {
        String sql = """
                INSERT INTO subjects (subject_name, credits, attendance_weight, midterm_weight, subject_id)
                VALUES (?, ?, ?, ?, ?)""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setParameters(ps, subject);
            ps.executeUpdate();
        }
    }

    /** @return false nếu không còn môn có mã này */
    public boolean update(Subject subject) throws SQLException {
        String sql = """
                UPDATE subjects SET subject_name = ?, credits = ?, attendance_weight = ?, midterm_weight = ?
                WHERE subject_id = ?""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setParameters(ps, subject);
            return ps.executeUpdate() > 0;
        }
    }

    /** Thứ tự tham số giống nhau ở insert và update. */
    private void setParameters(PreparedStatement ps, Subject s) throws SQLException {
        ps.setNString(1, s.subjectName());
        ps.setInt(2, s.credits());
        ps.setInt(3, s.attendanceWeight());
        ps.setInt(4, s.midtermWeight());
        ps.setString(5, s.subjectId());
    }

    /** Môn đã có điểm thì SQL Server từ chối xóa (lỗi 547). */
    public boolean delete(String subjectId) throws SQLException {
        String sql = "DELETE FROM subjects WHERE subject_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, subjectId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Số dòng điểm của môn, sẽ được tính lại nếu đổi hệ số hoặc tín chỉ. */
    public int countScores(String subjectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM scores WHERE subject_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
