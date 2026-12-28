package com.studentmanager.dao;

import com.studentmanager.model.ClassRoom;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng classes. */
public class ClassRoomDAO {

    public List<ClassRoom> findAll() throws SQLException {
        String sql = "SELECT c.class_id, c.class_name, c.course_year, c.faculty_id, f.faculty_name "
                + "FROM classes c JOIN faculties f ON c.faculty_id = f.faculty_id ORDER BY c.class_id";
        List<ClassRoom> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ClassRoom c = new ClassRoom(rs.getString("class_id"), rs.getString("class_name"),
                        rs.getInt("course_year"), rs.getString("faculty_id"));
                c.setFacultyName(rs.getString("faculty_name"));
                list.add(c);
            }
        }
        return list;
    }

    public int insert(ClassRoom c) throws SQLException {
        String sql = "INSERT INTO classes (class_id, class_name, course_year, faculty_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getClassId());
            ps.setString(2, c.getClassName());
            ps.setInt(3, c.getCourseYear());
            ps.setString(4, c.getFacultyId());
            return ps.executeUpdate();
        }
    }

    public int update(ClassRoom c) throws SQLException {
        String sql = "UPDATE classes SET class_name = ?, course_year = ?, faculty_id = ? WHERE class_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getClassName());
            ps.setInt(2, c.getCourseYear());
            ps.setString(3, c.getFacultyId());
            ps.setString(4, c.getClassId());
            return ps.executeUpdate();
        }
    }

    public int delete(String classId) throws SQLException {
        String sql = "DELETE FROM classes WHERE class_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, classId);
            return ps.executeUpdate();
        }
    }

    // TODO: search(keyword, facultyId), existsById — làm theo mẫu StudentDAO.
}
