package com.studentmanager.view;

import com.studentmanager.dao.ActivityLogDAO;
import com.studentmanager.dao.UserDAO;
import com.studentmanager.model.ActivityLog;
import com.studentmanager.model.LogAction;
import com.studentmanager.model.LogPeriod;
import com.studentmanager.model.User;
import com.studentmanager.util.UiUtil;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;

/** Nhật ký thao tác, chỉ xem và chỉ dành cho quản trị. */
public class ActivityLogPanel extends CrudPanel<ActivityLog> {

    /** Tên hiển thị của các bảng trong CSDL. */
    private static final Map<String, String> TABLES = Map.of(
            "users", "Tài khoản", "faculties", "Khoa", "classes", "Lớp", "students", "Sinh viên",
            "subjects", "Môn học", "semesters", "Học kỳ", "scores", "Điểm");

    private final transient ActivityLogDAO activityLogDAO = new ActivityLogDAO();
    private final transient UserDAO userDAO = new UserDAO();

    private final JComboBox<User> cboUser = UiUtil.filterCombo("Tất cả tài khoản");
    private final JComboBox<LogAction> cboAction = UiUtil.filterCombo("Tất cả thao tác", LogAction.values());
    private final JComboBox<LogPeriod> cboPeriod = UiUtil.filterCombo("Mọi thời gian", LogPeriod.values());

    public ActivityLogPanel() {
        super("Nhật ký thao tác", "Thời gian", "Tài khoản", "Thao tác", "Đối tượng", "Bản ghi");
        initUi();
    }

    @Override
    protected void loadLists() throws SQLException {
        UiUtil.setItems(cboUser, userDAO.search(""), User::username);
    }

    @Override
    protected List<JComboBox<?>> createFilters() {
        return List.of(cboUser, cboAction, cboPeriod);
    }

    @Override
    protected JComponent createSummary() {
        JLabel lblLimit = new JLabel("Mới nhất ở trên, mỗi lần hiện tối đa " + ActivityLogDAO.MAX_ROWS
                + " dòng. Dùng ô lọc hoặc từ khóa để tìm thao tác cũ hơn.");
        lblLimit.setForeground(UiUtil.MUTED);
        return lblLimit;
    }

    @Override
    protected List<ActivityLog> search(String keyword) throws SQLException {
        User user = (User) cboUser.getSelectedItem();
        return activityLogDAO.search(keyword, user == null ? null : user.userId(),
                (LogAction) cboAction.getSelectedItem(), (LogPeriod) cboPeriod.getSelectedItem());
    }

    @Override
    protected Object[] toRow(ActivityLog log) {
        String table = log.tableName();
        return new Object[] {log.createdAt(), log.username(), LogAction.labelOf(log.action()),
                table == null ? null : TABLES.getOrDefault(table, table), log.recordId()};
    }
}
