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

    public List<Subject> findAll() throws SQLException {
        String sql = "SELECT subject_id, subject_name, credits FROM subjects ORDER BY subject_id";
        List<Subject> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Subject(rs.getString("subject_id"), rs.getString("subject_name"),
                        rs.getInt("credits")));
            }
        }
        return list;
    }

    // TODO: search, existsById, insert, update, delete — làm theo mẫu FacultyDAO / StudentDAO.
}
