package com.studentmanager.view;

import com.studentmanager.dao.StudentDAO;
import com.studentmanager.dao.UserDAO;
import com.studentmanager.model.LogAction;
import com.studentmanager.model.Role;
import com.studentmanager.model.Student;
import com.studentmanager.model.User;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import com.studentmanager.util.ValidationException;
import com.studentmanager.util.Validator;
import java.awt.Component;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Quản lý tài khoản, chỉ quản trị mới thấy màn hình này.
 * Không có chức năng xóa mà chỉ khóa, vì nhật ký thao tác vẫn cần giữ tên người đã làm.
 *
 * <p>Tài khoản quyền Sinh viên phải gắn với một sinh viên, và mỗi sinh viên chỉ có một tài khoản.
 * Vì vậy ô chọn sinh viên chỉ hiện người chưa có tài khoản, còn họ tên luôn lấy theo hồ sơ.
 *
 * <p>Quản trị không được tự khóa hay tự bỏ quyền của mình, nên hệ thống luôn còn ít nhất một quản trị.
 */
public class UserPanel extends CrudPanel<User> {

    private final transient UserDAO userDAO = new UserDAO();
    private final transient StudentDAO studentDAO = new StudentDAO();
    private transient List<Student> students = List.of();
    /** Mã các sinh viên đã có tài khoản. */
    private final transient Set<String> linkedIds = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

    private final JTextField txtUsername = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JComboBox<Role> cboRole = new JComboBox<>(Role.values());
    private final JComboBox<Student> cboStudent = new JComboBox<>();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JButton btnActive = UiUtil.button("Khóa", "lock", 'K');

    public UserPanel() {
        super("Quản lý tài khoản",
                "Tên đăng nhập", "Họ và tên", "Quyền", "Mã sinh viên", "Trạng thái");
        initUi();
        clearForm();
    }

    /** Danh sách sinh viên được nạp lại vì có thể vừa thêm mới ở màn hình Sinh viên. */
    @Override
    protected void loadLists() throws SQLException {
        students = studentDAO.search("", null, null, null);
        linkedIds.clear();
        userDAO.search("").stream().map(User::studentId).filter(Objects::nonNull).forEach(linkedIds::add);
        showStudents();
    }

    /** Chỉ hiện sinh viên chưa có tài khoản, và sinh viên của chính tài khoản đang sửa. */
    private void showStudents() {
        String ownId = selectedItem() == null ? null : selectedItem().studentId();
        UiUtil.setItems(cboStudent, students.stream()
                .filter(s -> !linkedIds.contains(s.studentId()) || s.studentId().equalsIgnoreCase(ownId))
                .toList(), Student::studentId);
    }

    @Override
    protected List<User> search(String keyword) throws SQLException {
        return userDAO.search(keyword);
    }

    @Override
    protected Object[] toRow(User u) {
        return new Object[] {u.username(), u.fullName(), u.role(), u.studentId(),
                u.active() ? "Hoạt động" : "Đã khóa"};
    }

    @Override
    protected String tableName() {
        return "users";
    }

    @Override
    protected String recordId(User u) {
        return u.username();
    }

    @Override
    protected JComponent createForm() {
        txtPassword.putClientProperty("FlatLaf.style", "showRevealButton: true");
        cboRole.addActionListener(e -> onRoleChanged());
        cboStudent.addActionListener(e -> onStudentChanged());
        cboStudent.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focused) {
                return super.getListCellRendererComponent(list, value == null ? studentPlaceholder() : value,
                        index, selected, focused);
            }
        });
        return UiUtil.form(5, "Tên đăng nhập *", txtUsername, "Quyền *", cboRole, "Mã sinh viên", cboStudent,
                "Họ và tên *", txtName, "Mật khẩu *", txtPassword);
    }

    private boolean isStudentRole() {
        return cboRole.getSelectedItem() == Role.STUDENT;
    }

    /** Chữ hiện trong ô chọn khi chưa chọn sinh viên nào. */
    private String studentPlaceholder() {
        if (!isStudentRole()) {
            return "Chỉ cho sinh viên";
        }
        return cboStudent.getItemCount() == 0 ? "Mọi sinh viên đã có tài khoản" : "Chọn sinh viên";
    }

    /** Quyền Sinh viên thì chọn sinh viên và không gõ họ tên, các quyền khác thì ngược lại. */
    private void onRoleChanged() {
        boolean student = isStudentRole();
        boolean wasStudent = !txtName.isEditable();
        cboStudent.setEnabled(student);
        txtName.setEditable(!student);
        txtName.putClientProperty("JTextField.placeholderText", student ? "Tự điền theo sinh viên" : null);
        if (student) {
            onStudentChanged();
        } else {
            cboStudent.setSelectedIndex(-1);
            cboStudent.putClientProperty("JComponent.outline", null);
            if (wasStudent) {
                txtName.setText(selectedItem() == null ? "" : selectedItem().fullName());
            }
        }
    }

    /** Họ tên của tài khoản sinh viên luôn lấy theo hồ sơ, để không bị gõ sai. */
    private void onStudentChanged() {
        if (isStudentRole()) {
            Student student = (Student) cboStudent.getSelectedItem();
            txtName.setText(student == null ? "" : student.fullName());
        }
    }

    @Override
    protected List<JButton> createRowButtons() {
        JButton btnReset = UiUtil.button("Đặt lại mật khẩu", "key-round", 'L');
        btnActive.addActionListener(e -> toggleActive());
        btnReset.addActionListener(e ->
                new PasswordDialog(SwingUtilities.getWindowAncestor(this), selectedItem()).setVisible(true));
        return List.of(btnActive, btnReset);
    }

    private static boolean isCurrentUser(User user) {
        return user.userId() == Session.getCurrentUser().userId();
    }

    private void toggleActive() {
        User user = selectedItem();
        try {
            if (SessionCheck.expired(this)) {
                return;
            }
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);
            return;
        }
        if (isCurrentUser(user)) {
            MessageUtil.warning(this, "Không thể tự khóa tài khoản đang đăng nhập.");
            return;
        }
        if (user.active() && !MessageUtil.confirm(this,
                "Khóa tài khoản " + user + "?\nNgười này sẽ không đăng nhập được cho đến khi được mở khóa.", "Khóa")) {
            return;
        }
        try {
            if (userDAO.setActive(user.userId(), !user.active())) {
                ActivityLogger.log(user.active() ? LogAction.LOCK : LogAction.UNLOCK, tableName(), recordId(user));
            } else {
                MessageUtil.warning(this, "Tài khoản này không còn trong cơ sở dữ liệu.");
            }
            reload();
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);
        }
    }

    @Override
    protected void fillForm(User u) {
        txtUsername.setText(u.username());
        txtUsername.setEditable(false);
        cboRole.setSelectedItem(u.role());
        cboRole.setEnabled(!isCurrentUser(u));
        UiUtil.selectItem(cboStudent, s -> s.studentId().equalsIgnoreCase(u.studentId()));
        if (cboStudent.getSelectedIndex() < 0) {
            txtName.setText(u.fullName());   // không phải sinh viên, hoặc hồ sơ sinh viên đã bị xóa
        }
        setPasswordEnabled(false);
        btnActive.setText(u.active() ? "Khóa" : "Mở khóa");
    }

    @Override
    protected void clearForm() {
        txtUsername.setEditable(true);
        cboRole.setEnabled(true);
        cboRole.setSelectedItem(Role.USER);
        setPasswordEnabled(true);
        btnActive.setText("Khóa");
        showStudents();
        for (JTextField field : List.of(txtUsername, txtName, txtPassword)) {
            field.setText("");
            field.putClientProperty("JComponent.outline", null);
        }
    }

    /** Ô mật khẩu chỉ dùng khi thêm tài khoản, sau đó phải qua nút Đặt lại mật khẩu. */
    private void setPasswordEnabled(boolean enabled) {
        txtPassword.setEnabled(enabled);
        txtPassword.putClientProperty("JTextField.placeholderText",
                enabled ? "Ít nhất 6 ký tự" : "Dùng nút Đặt lại mật khẩu");
    }

    @Override
    protected User readForm() throws ValidationException {
        User current = selectedItem();
        Validator v = new Validator();
        String username = current != null ? current.username() : v.username(txtUsername, "Tên đăng nhập");
        Role role = v.choice(cboRole, "quyền");
        Student student = null;
        String name;
        if (role == Role.STUDENT) {
            student = v.choice(cboStudent, "sinh viên");
            name = student == null ? null : student.fullName();
            txtName.putClientProperty("JComponent.outline", null);
        } else {
            name = v.text(txtName, "Họ và tên", true, 100);
        }
        if (current == null) {
            char[] password = v.newPassword(txtPassword, "Mật khẩu");
            if (password != null) {
                Arrays.fill(password, '\0');   // ở đây chỉ kiểm tra, insert sẽ đọc lại
            }
        }
        v.throwIfInvalid();
        return new User(current == null ? 0 : current.userId(), username, name, role,
                current == null || current.active(), student == null ? null : student.studentId());
    }

    @Override
    protected void insert(User u) throws SQLException {
        char[] password = txtPassword.getPassword();
        try {
            userDAO.insert(u, password);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    @Override
    protected boolean update(User u) throws SQLException {
        boolean saved = userDAO.update(u);
        if (saved && isCurrentUser(u)) {
            Session.setCurrentUser(u);
        }
        return saved;
    }

    @Override
    protected boolean supportsDelete() {
        return false;
    }
}
