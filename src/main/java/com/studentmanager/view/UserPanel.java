package com.studentmanager.view;

import com.studentmanager.dao.UserDAO;
import com.studentmanager.model.User;
import java.sql.SQLException;
import java.util.List;

/**
 * Quản lý tài khoản. Hiện mới xem và tìm kiếm.
 *
 * <p>TODO(Sơn) 1.3: thêm, sửa, khóa, đặt lại mật khẩu.
 * <p>TODO(Sơn) 1.4: bảng nhật ký thao tác, đọc bằng ActivityLogDAO.
 */
public class UserPanel extends CrudPanel<User> {

    private final transient UserDAO userDAO = new UserDAO();

    public UserPanel() {
        super("Quản lý tài khoản",
                "Tên đăng nhập", "Họ và tên", "Quyền", "Trạng thái");
        initUi();
    }

    @Override
    protected List<User> search(String keyword) throws SQLException {
        return userDAO.search(keyword);
    }

    @Override
    protected Object[] toRow(User s) {
        return new Object[] {s.username(), s.fullName(), s.role(), s.active() ? "Hoạt động" : "Đã khóa"};
    }
}
