package com.studentmanager.dao;

import com.studentmanager.model.Semester;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Truy xuất bảng semesters. */
public class SemesterDAO {

    public List<Semester> search(String keyword) throws SQLException {
        String sql = """
                SELECT semester_id, semester_name, start_date, end_date
                FROM semesters
                WHERE CONCAT_WS(CHAR(10), semester_id, semester_name) COLLATE %s LIKE ?
                ORDER BY start_date DESC""".formatted(DaoUtil.collation(keyword));
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, DaoUtil.contains(keyword));
            try (ResultSet rs = ps.executeQuery()) {
                List<Semester> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    /** Học kỳ khác có thời gian giao với học kỳ này, dù chỉ một ngày. Rỗng nếu không có. */
    public Optional<Semester> findOverlap(Semester semester) throws SQLException {
        String sql = """
                SELECT TOP 1 semester_id, semester_name, start_date, end_date
                FROM semesters
                WHERE semester_id <> ? AND start_date <= ? AND end_date >= ?
                ORDER BY start_date""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, semester.semesterId());
            ps.setObject(2, semester.endDate());
            ps.setObject(3, semester.startDate());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    private Semester map(ResultSet rs) throws SQLException {
        return new Semester(rs.getString("semester_id"), rs.getString("semester_name"),
                rs.getObject("start_date", LocalDate.class), rs.getObject("end_date", LocalDate.class));
    }

    public void insert(Semester semester) throws SQLException {
        String sql = "INSERT INTO semesters (semester_name, start_date, end_date, semester_id) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setParameters(ps, semester);
            ps.executeUpdate();
        }
    }

    /** @return false nếu không còn học kỳ có mã này */
    public boolean update(Semester semester) throws SQLException {
        String sql = "UPDATE semesters SET semester_name = ?, start_date = ?, end_date = ? WHERE semester_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setParameters(ps, semester);
            return ps.executeUpdate() > 0;
        }
    }

    /** Thứ tự tham số giống nhau ở insert và update. */
    private void setParameters(PreparedStatement ps, Semester s) throws SQLException {
        ps.setNString(1, s.semesterName());
        ps.setObject(2, s.startDate());
        ps.setObject(3, s.endDate());
        ps.setString(4, s.semesterId());
    }

    /** Học kỳ đã có điểm thì SQL Server từ chối xóa (lỗi 547). */
    public boolean delete(String semesterId) throws SQLException {
        String sql = "DELETE FROM semesters WHERE semester_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, semesterId);
            return ps.executeUpdate() > 0;
        }
    }
}
