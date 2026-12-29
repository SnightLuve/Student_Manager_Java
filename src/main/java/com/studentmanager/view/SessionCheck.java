package com.studentmanager.view;

import com.studentmanager.dao.UserDAO;
import com.studentmanager.model.User;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.Session;
import java.awt.Component;
import java.awt.Window;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;
import javax.swing.SwingUtilities;

/**
 * Đọc lại tài khoản đang đăng nhập trước mỗi lần tải hoặc ghi dữ liệu,
 * để người vừa bị khóa hay đổi quyền không dùng tiếp được cửa sổ đang mở.
 */
final class SessionCheck {

    private static final UserDAO USER_DAO = new UserDAO();

    private SessionCheck() {
    }

    /**
     * @return true nếu phiên không còn dùng được: đã báo cho người dùng và quay về màn hình đăng nhập,
     *         nơi gọi phải dừng ngay
     */
    static boolean expired(Component parent) throws SQLException {
        User user = Session.getCurrentUser();
        if (user == null) {
            return true;
        }
        Optional<User> latest = USER_DAO.findById(user.userId());
        String reason = null;
        if (latest.isEmpty() || !latest.get().active()) {
            reason = "Tài khoản của bạn đã bị khóa.";
        } else if (latest.get().role() != user.role()
                || !Objects.equals(latest.get().studentId(), user.studentId())) {
            reason = "Quyền hoặc hồ sơ của tài khoản đã thay đổi. Hãy đăng nhập lại.";
        }
        if (reason == null) {
            Session.setCurrentUser(latest.get());   // họ tên có thể vừa được sửa
            return false;
        }
        MessageUtil.warning(parent, reason);
        Window window = parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        while (window != null && !(window instanceof MainFrame)) {
            window = window.getOwner();   // từ hộp thoại đi lên cửa sổ chính
        }
        if (window instanceof MainFrame mainFrame) {
            mainFrame.openLogin();
        }
        return true;
    }
}
