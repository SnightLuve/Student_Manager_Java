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

    // TODO(Sơn) 4.1: insert, update, delete - làm theo FacultyDAO
}
