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

    /** Tìm gần đúng theo mã lớp, tên lớp hoặc tên khoa. Từ khóa rỗng thì trả về tất cả. */
    public List<ClassRoom> search(String keyword) throws SQLException {
        String sql = """
                SELECT c.class_id, c.class_name, c.course_year, c.faculty_id, f.faculty_name
                FROM classes c JOIN faculties f ON f.faculty_id = c.faculty_id
                WHERE c.class_id LIKE ? OR c.class_name LIKE ? OR f.faculty_name LIKE ?
                ORDER BY c.class_id""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String pattern = DaoUtil.contains(keyword);
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
            ps.setNString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                List<ClassRoom> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new ClassRoom(rs.getString("class_id"), rs.getString("class_name"), rs.getInt("course_year"),
                            rs.getString("faculty_id"), rs.getString("faculty_name")));
                }
                return list;
            }
        }
    }

    public void insert(ClassRoom classRoom) throws SQLException {
        String sql = "INSERT INTO classes (class_id, class_name, course_year, faculty_id) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, classRoom.classId());
            ps.setNString(2, classRoom.className());
            ps.setInt(3, classRoom.courseYear());
            ps.setString(4, classRoom.facultyId());
            ps.executeUpdate();
        }
    }

    /** @return false nếu không còn lớp có mã này */
    public boolean update(ClassRoom classRoom) throws SQLException {
        String sql = "UPDATE classes SET class_name = ?, course_year = ?, faculty_id = ? WHERE class_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, classRoom.className());
            ps.setInt(2, classRoom.courseYear());
            ps.setString(3, classRoom.facultyId());
            ps.setString(4, classRoom.classId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Lớp còn sinh viên thì SQL Server từ chối xóa (lỗi 547). */
    public boolean delete(String classId) throws SQLException {
        String sql = "DELETE FROM classes WHERE class_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, classId);
            return ps.executeUpdate() > 0;
        }
    }
}
