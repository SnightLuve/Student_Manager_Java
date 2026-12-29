package com.studentmanager.dao;

import com.studentmanager.model.Student;
import com.studentmanager.model.StudentStatus;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng students. */
public class StudentDAO {

    private static final String INSERT = """
            INSERT INTO students (full_name, gender, date_of_birth, email, phone, address, status, class_id,
                                  student_id, photo)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";

    /**
     * Tìm sinh viên thỏa đồng thời từ khóa và các điều kiện lọc.
     * Điều kiện nào là null thì COALESCE trả về chính cột đó, nên luôn đúng và không lọc gì.
     */
    public List<Student> search(String keyword, String facultyId, String classId, StudentStatus status)
            throws SQLException {
        String sql = """
                SELECT s.student_id, s.full_name, s.gender, s.date_of_birth, s.email, s.phone, s.address,
                       s.status, s.class_id
                FROM students s
                JOIN classes c ON c.class_id = s.class_id
                WHERE CONCAT_WS(CHAR(10), s.student_id, s.full_name, s.email, s.phone) COLLATE %s LIKE ?
                  AND c.faculty_id = COALESCE(?, c.faculty_id)
                  AND s.class_id = COALESCE(?, s.class_id)
                  AND s.status = COALESCE(?, s.status)
                ORDER BY s.student_id""".formatted(DaoUtil.collation(keyword));
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, DaoUtil.contains(keyword));
            ps.setString(2, facultyId);
            ps.setString(3, classId);
            ps.setString(4, status == null ? null : status.name());
            try (ResultSet rs = ps.executeQuery()) {
                List<Student> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    /** Danh sách sinh viên của một lớp, xếp theo mã. */
    public List<Student> findByClass(String classId) throws SQLException {
        String sql = """
                SELECT student_id, full_name, gender, date_of_birth, email, phone, address, status, class_id
                FROM students
                WHERE class_id = ?
                ORDER BY student_id""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Student> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(rs.getString("student_id"), rs.getString("full_name"), rs.getString("gender"),
                rs.getObject("date_of_birth", LocalDate.class), rs.getString("email"),
                rs.getString("phone"), rs.getString("address"),
                StudentStatus.valueOf(rs.getString("status")), rs.getString("class_id"));
    }

    /** @param photo ảnh JPG, null nếu không có */
    public void insert(Student student, byte[] photo) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            setParameters(ps, student);
            ps.setString(9, student.studentId());
            ps.setBytes(10, photo);
            ps.executeUpdate();
        }
    }

    /** Thêm nhiều sinh viên trong một transaction: một người bị lỗi thì không thêm ai. */
    public void insertAll(List<Student> students) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            con.setAutoCommit(false);
            try {
                for (Student student : students) {
                    setParameters(ps, student);
                    ps.setString(9, student.studentId());
                    ps.setBytes(10, null);
                    ps.addBatch();
                }
                ps.executeBatch();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Sửa sinh viên, đồng thời đổi họ tên trên tài khoản của sinh viên đó (nếu có) trong cùng một transaction.
     *
     * @param photoChanged false thì giữ nguyên ảnh đang có, bỏ qua tham số photo
     * @return false nếu không còn sinh viên có mã này
     */
    public boolean update(Student student, boolean photoChanged, byte[] photo) throws SQLException {
        String sql = """
                UPDATE students SET full_name = ?, gender = ?, date_of_birth = ?, email = ?, phone = ?,
                       address = ?, status = ?, class_id = ?,
                       photo = CASE WHEN ? = 1 THEN ? ELSE photo END
                WHERE student_id = ?""";
        String userSql = "UPDATE users SET full_name = ? WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             PreparedStatement userPs = con.prepareStatement(userSql)) {
            con.setAutoCommit(false);
            try {
                setParameters(ps, student);
                ps.setInt(9, photoChanged ? 1 : 0);
                ps.setBytes(10, photo);
                ps.setString(11, student.studentId());
                boolean found = ps.executeUpdate() > 0;
                userPs.setNString(1, student.fullName());
                userPs.setString(2, student.studentId());
                userPs.executeUpdate();
                con.commit();
                return found;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** 8 tham số đầu, giống nhau ở insert và update. */
    private void setParameters(PreparedStatement ps, Student s) throws SQLException {
        ps.setNString(1, s.fullName());
        ps.setNString(2, s.gender());
        ps.setObject(3, s.dateOfBirth());
        ps.setString(4, s.email());
        ps.setString(5, s.phone());
        ps.setNString(6, s.address());
        ps.setString(7, s.status().name());
        ps.setString(8, s.classId());
    }

    /** Điểm của sinh viên bị xóa theo (ON DELETE CASCADE). */
    public boolean delete(String studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Số dòng điểm sẽ mất nếu xóa sinh viên này. */
    public int countScores(String studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM scores WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Ảnh của sinh viên, null nếu chưa có. Đọc riêng để danh sách sinh viên tải nhanh. */
    public byte[] findPhoto(String studentId) throws SQLException {
        String sql = "SELECT photo FROM students WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBytes("photo") : null;
            }
        }
    }
}
