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

    public List<Student> search(String keyword) throws SQLException {
        String sql = """
                SELECT student_id, full_name, gender, date_of_birth, email, phone, address, status, class_id
                FROM students
                WHERE student_id LIKE ? OR full_name LIKE ? OR email LIKE ? OR phone LIKE ?
                ORDER BY student_id""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String pattern = DaoUtil.contains(keyword);
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
            ps.setNString(3, pattern);
            ps.setNString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                List<Student> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new Student(rs.getString("student_id"), rs.getString("full_name"), rs.getString("gender"),
                            rs.getObject("date_of_birth", LocalDate.class), rs.getString("email"),
                            rs.getString("phone"), rs.getString("address"),
                            StudentStatus.valueOf(rs.getString("status")), rs.getString("class_id")));
                }
                return list;
            }
        }
    }

    // TODO(Huy) 3.1: insert, update, delete - làm theo FacultyDAO
    // TODO(Huy) 3.2: thêm điều kiện lọc theo khoa, lớp, trạng thái
    // TODO(Huy) 3.3: findPhoto(studentId), updatePhoto(studentId, byte[])
}
