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
        String sql = """
                SELECT user_id, username, full_name, role, is_active, student_id, password_hash
                FROM users WHERE username = ?""";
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

    /** Đọc lại một tài khoản, rỗng nếu không còn. */
    public Optional<User> findById(int userId) throws SQLException {
        String sql = "SELECT user_id, username, full_name, role, is_active, student_id FROM users WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<User> search(String keyword) throws SQLException {
        String sql = """
                SELECT user_id, username, full_name, role, is_active, student_id FROM users
                WHERE CONCAT_WS(CHAR(10), username, full_name, student_id) COLLATE %s LIKE ?
                ORDER BY username""".formatted(DaoUtil.collation(keyword));
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, DaoUtil.contains(keyword));
            try (ResultSet rs = ps.executeQuery()) {
                List<User> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    /** Tài khoản mới luôn ở trạng thái hoạt động. Trùng tên đăng nhập thì SQL Server báo lỗi 2627. */
    public void insert(User user, char[] password) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, full_name, role, student_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.username());
            ps.setString(2, PasswordUtil.hash(password));
            ps.setNString(3, user.fullName());
            ps.setString(4, user.role().name());
            ps.setString(5, user.studentId());
            ps.executeUpdate();
        }
    }

    /**
     * Sửa họ tên, quyền và sinh viên gắn với tài khoản. Tên đăng nhập, mật khẩu và trạng thái khóa giữ nguyên.
     *
     * @return false nếu không còn tài khoản này
     */
    public boolean update(User user) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, role = ?, student_id = ? WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, user.fullName());
            ps.setString(2, user.role().name());
            ps.setString(3, user.studentId());
            ps.setInt(4, user.userId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Khóa hoặc mở khóa. Dùng thay cho xóa, vì nhật ký vẫn cần biết ai đã thao tác. */
    public boolean setActive(int userId, boolean active) throws SQLException {
        String sql = "UPDATE users SET is_active = ? WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Quản trị đặt mật khẩu mới cho người khác, không cần biết mật khẩu cũ. */
    public boolean resetPassword(int userId, char[] newPassword) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            return savePassword(con, userId, newPassword);
        }
    }

    /**
     * Người dùng tự đổi mật khẩu của mình.
     *
     * @return false nếu mật khẩu hiện tại không đúng
     */
    public boolean changePassword(int userId, char[] currentPassword, char[] newPassword) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !PasswordUtil.verify(currentPassword, rs.getString("password_hash"))) {
                    return false;
                }
            }
            return savePassword(con, userId, newPassword);
        }
    }

    private boolean savePassword(Connection con, int userId, char[] password) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE users SET password_hash = ? WHERE user_id = ?")) {
            ps.setString(1, PasswordUtil.hash(password));
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("user_id"), rs.getString("username"), rs.getString("full_name"),
                Role.valueOf(rs.getString("role")), rs.getBoolean("is_active"),
                rs.getString("student_id"));
    }
}
