package com.studentmanager.dao;

import com.studentmanager.model.Role;
import com.studentmanager.model.User;
import com.studentmanager.util.DBConnection;
import com.studentmanager.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Truy xuất bảng users. */
public class UserDAO {

    /**
     * Kiểm tra tên đăng nhập và mật khẩu.
     *
     * @return tài khoản nếu đúng (kể cả đang bị khóa), rỗng nếu sai
     */
    public Optional<User> authenticate(String username, char[] password) throws SQLException {
        String sql = "SELECT user_id, username, full_name, role, is_active, password_hash FROM users WHERE username = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    return Optional.of(map(rs));
                }
                return Optional.empty();
            }
        }
    }

    public List<User> search(String keyword) throws SQLException {
        String sql = """
                SELECT user_id, username, full_name, role, is_active FROM users
                WHERE username LIKE ? OR full_name LIKE ?
                ORDER BY username""";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String pattern = DaoUtil.contains(keyword);
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                List<User> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    // TODO(Sơn) 1.2: changePassword(userId, matKhauMoi) - băm bằng PasswordUtil.hash
    // TODO(Sơn) 1.3: insert, update, setActive (khóa thay cho xóa), resetPassword

    private User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("user_id"), rs.getString("username"), rs.getString("full_name"),
                Role.valueOf(rs.getString("role")), rs.getBoolean("is_active"));
    }
}
