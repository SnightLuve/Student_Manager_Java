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

    public List<ClassRoom> search(String keyword) throws SQLException {
        String sql = """
                SELECT c.class_id, c.class_name, c.course_year, c.faculty_id, f.faculty_name
                FROM classes c JOIN faculties f ON f.faculty_id = c.faculty_id
                WHERE c.class_id LIKE ? OR c.class_name LIKE ?
                ORDER BY c.class_id""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String pattern = DaoUtil.contains(keyword);
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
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

    // TODO(Huy) 2.2: insert, update, delete - làm theo FacultyDAO
}
