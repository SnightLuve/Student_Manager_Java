package com.studentmanager.dao;

import com.studentmanager.model.Faculty;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy xuất bảng faculties. Đây là DAO MẪU đầy đủ thêm, sửa, xóa, tìm kiếm:
 * các DAO khác làm theo lớp này.
 */
public class FacultyDAO {

    /** Tìm gần đúng theo mã hoặc tên, xem {@link DaoUtil#collation}. Từ khóa rỗng thì trả về tất cả. */
    public List<Faculty> search(String keyword) throws SQLException {
        String sql = """
                SELECT faculty_id, faculty_name, phone FROM faculties
                WHERE CONCAT_WS(CHAR(10), faculty_id, faculty_name) COLLATE %s LIKE ?
                ORDER BY faculty_id""".formatted(DaoUtil.collation(keyword));
        // try-with-resources tự đóng kết nối, câu lệnh và kết quả, kể cả khi có lỗi
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, DaoUtil.contains(keyword));
            try (ResultSet rs = ps.executeQuery()) {
                List<Faculty> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new Faculty(rs.getString("faculty_id"), rs.getString("faculty_name"), rs.getString("phone")));
                }
                return list;
            }
        }
    }

    /** Trùng mã hoặc tên thì SQL Server báo lỗi 2627, MessageUtil dịch sang tiếng Việt. */
    public void insert(Faculty faculty) throws SQLException {
        String sql = "INSERT INTO faculties (faculty_id, faculty_name, phone) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, faculty.facultyId());
            ps.setNString(2, faculty.facultyName());
            ps.setString(3, faculty.phone());
            ps.executeUpdate();
        }
    }

    /** @return false nếu không còn khoa có mã này */
    public boolean update(Faculty faculty) throws SQLException {
        String sql = "UPDATE faculties SET faculty_name = ?, phone = ? WHERE faculty_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, faculty.facultyName());
            ps.setString(2, faculty.phone());
            ps.setString(3, faculty.facultyId());
            return ps.executeUpdate() > 0;
        }
    }

    /** @return false nếu không còn khoa có mã này */
    public boolean delete(String facultyId) throws SQLException {
        String sql = "DELETE FROM faculties WHERE faculty_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, facultyId);
            return ps.executeUpdate() > 0;
        }
    }
}
