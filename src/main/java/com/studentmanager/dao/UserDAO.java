package com.studentmanager.dao;

import com.studentmanager.model.User;
import com.studentmanager.util.DBConnection;
import com.studentmanager.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Truy xuất bảng users. */
public class UserDAO {

    /**
     * Kiểm tra đăng nhập.
     *
     * @return User nếu đúng tài khoản/mật khẩu, null nếu sai.
     */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT user_id, username, full_name, role FROM users "
                + "WHERE username = ? AND password_hash = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("user_id"), rs.getString("username"),
                            rs.getString("full_name"), User.Role.valueOf(rs.getString("role")));
                }
                return null;
            }
        }
    }

    /**
     * Đổi mật khẩu.
     *
     * @return true nếu đổi thành công, false nếu mật khẩu cũ sai.
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ? AND password_hash = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(newPassword));
            ps.setInt(2, userId);
            ps.setString(3, PasswordUtil.hash(oldPassword));
            return ps.executeUpdate() > 0;
        }
    }

    // TODO (mở rộng): findAll, insert, update, delete để làm màn hình Quản lý tài khoản cho ADMIN.
}
