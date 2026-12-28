package com.studentmanager.dao;

import com.studentmanager.model.Student;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy xuất bảng students. Đây là DAO MẪU đầy đủ — các DAO khác làm theo cấu trúc này.
 */
public class StudentDAO {

    private static final String SELECT_BASE =
            "SELECT s.student_id, s.full_name, s.gender, s.date_of_birth, s.email, s.phone, "
            + "s.address, s.class_id, c.class_name "
            + "FROM students s JOIN classes c ON s.class_id = c.class_id ";

    public List<Student> findAll() throws SQLException {
        return search("", null);
    }

    /**
     * Tìm kiếm kết hợp nhiều điều kiện.
     *
     * @param keyword từ khóa gần đúng theo mã, họ tên, email, số điện thoại (rỗng = tất cả)
     * @param classId lọc theo lớp (null = tất cả lớp)
     */
    public List<Student> search(String keyword, String classId) throws SQLException {
        String sql = SELECT_BASE
                + "WHERE (s.student_id LIKE ? OR s.full_name LIKE ? OR s.email LIKE ? OR s.phone LIKE ?) "
                + "AND (? IS NULL OR s.class_id = ?) "
                + "ORDER BY s.student_id";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);
            ps.setString(5, classId);
            ps.setString(6, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Student findById(String studentId) throws SQLException {
        String sql = SELECT_BASE + "WHERE s.student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean existsById(String studentId) throws SQLException {
        return findById(studentId) != null;
    }

    /** Kiểm tra email đã được sinh viên khác dùng chưa (bỏ qua sinh viên excludeId). */
    public boolean existsEmail(String email, String excludeId) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE email = ? AND student_id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, excludeId == null ? "" : excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(Student s) throws SQLException {
        String sql = "INSERT INTO students (student_id, full_name, gender, date_of_birth, email, phone, address, class_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getStudentId());
            fillCommon(ps, s, 2);
            return ps.executeUpdate();
        }
    }

    public int update(Student s) throws SQLException {
        String sql = "UPDATE students SET full_name = ?, gender = ?, date_of_birth = ?, email = ?, "
                + "phone = ?, address = ?, class_id = ? WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fillCommon(ps, s, 1);
            ps.setString(8, s.getStudentId());
            return ps.executeUpdate();
        }
    }

    public int delete(String studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            return ps.executeUpdate();
        }
    }

    /** Gán 7 tham số chung (full_name .. class_id) bắt đầu từ vị trí start. */
    private void fillCommon(PreparedStatement ps, Student s, int start) throws SQLException {
        ps.setString(start, s.getFullName());
        ps.setString(start + 1, s.getGender());
        ps.setDate(start + 2, Date.valueOf(s.getDateOfBirth()));
        ps.setString(start + 3, s.getEmail());
        ps.setString(start + 4, s.getPhone());
        ps.setString(start + 5, s.getAddress());
        ps.setString(start + 6, s.getClassId());
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getString("student_id"));
        s.setFullName(rs.getString("full_name"));
        s.setGender(rs.getString("gender"));
        Date dob = rs.getDate("date_of_birth");
        s.setDateOfBirth(dob == null ? null : dob.toLocalDate());
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));
        s.setAddress(rs.getString("address"));
        s.setClassId(rs.getString("class_id"));
        s.setClassName(rs.getString("class_name"));
        return s;
    }
}
