package com.studentmanager.dao;

import com.studentmanager.model.Semester;
import com.studentmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng semesters. */
public class SemesterDAO {

    public List<Semester> search(String keyword) throws SQLException {
        String sql = """
                SELECT semester_id, semester_name, start_date, end_date
                FROM semesters
                WHERE CONCAT_WS(CHAR(10), semester_id, semester_name) COLLATE %s LIKE ?
                ORDER BY start_date DESC""".formatted(DaoUtil.collation(keyword));
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, DaoUtil.contains(keyword));
            try (ResultSet rs = ps.executeQuery()) {
                List<Semester> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new Semester(rs.getString("semester_id"), rs.getString("semester_name"),
                            rs.getObject("start_date", LocalDate.class), rs.getObject("end_date", LocalDate.class)));
                }
                return list;
            }
        }
    }

    // TODO(Sơn) 4.2: insert, update, delete - làm theo FacultyDAO
}
