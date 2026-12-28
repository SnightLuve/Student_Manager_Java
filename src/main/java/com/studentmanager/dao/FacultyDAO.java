package com.studentmanager.dao;

import com.studentmanager.model.Faculty;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng faculties. */
public class FacultyDAO {

    public List<Faculty> findAll() throws SQLException {
        return search("");
    }

    /** Tìm gần đúng theo mã hoặc tên khoa. */
    public List<Faculty> search(String keyword) throws SQLException {
        String sql = "SELECT faculty_id, faculty_name FROM faculties "
                + "WHERE faculty_id LIKE ? OR faculty_name LIKE ? ORDER BY faculty_id";
        List<Faculty> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Faculty(rs.getString("faculty_id"), rs.getString("faculty_name")));
                }
            }
        }
        return list;
    }

    public boolean existsById(String facultyId) throws SQLException {
        String sql = "SELECT 1 FROM faculties WHERE faculty_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, facultyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(Faculty f) throws SQLException {
        String sql = "INSERT INTO faculties (faculty_id, faculty_name) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getFacultyId());
            ps.setString(2, f.getFacultyName());
            return ps.executeUpdate();
        }
    }

    public int update(Faculty f) throws SQLException {
        String sql = "UPDATE faculties SET faculty_name = ? WHERE faculty_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getFacultyName());
            ps.setString(2, f.getFacultyId());
            return ps.executeUpdate();
        }
    }

    public int delete(String facultyId) throws SQLException {
        String sql = "DELETE FROM faculties WHERE faculty_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, facultyId);
            return ps.executeUpdate();
        }
    }
}
