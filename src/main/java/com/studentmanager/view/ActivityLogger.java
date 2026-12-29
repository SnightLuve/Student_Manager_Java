package com.studentmanager.view;

import com.studentmanager.dao.ActivityLogDAO;
import com.studentmanager.model.LogAction;
import com.studentmanager.model.User;
import com.studentmanager.util.Session;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Ghi nhật ký thao tác của người đang đăng nhập. Gọi sau khi thao tác đã thành công. */
final class ActivityLogger {

    private static final Logger LOGGER = Logger.getLogger(ActivityLogger.class.getName());
    private static final ActivityLogDAO DAO = new ActivityLogDAO();

    private ActivityLogger() {
    }

    /**
     * Lỗi khi ghi nhật ký chỉ ghi ra log, không báo cho người dùng: thao tác chính đã xong,
     * hiện hộp thoại lỗi sẽ làm họ tưởng dữ liệu chưa được lưu.
     */
    static void log(LogAction action, String tableName, String recordId) {
        User user = Session.getCurrentUser();
        if (user == null) {
            return;
        }
        try {
            DAO.insert(user.userId(), action, tableName, recordId);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, e, () -> "Không ghi được nhật ký " + action.name() + " " + recordId);
        }
    }
}
