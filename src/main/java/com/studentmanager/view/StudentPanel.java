package com.studentmanager.view;

import com.studentmanager.dao.ClassRoomDAO;
import com.studentmanager.dao.StudentDAO;
import com.studentmanager.model.ClassRoom;
import com.studentmanager.model.Student;
import com.studentmanager.model.StudentStatus;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import com.studentmanager.util.ValidationException;
import com.studentmanager.util.Validator;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Quản lý sinh viên. Mọi tài khoản được thêm và sửa, chỉ quản trị được xóa.
 *
 * <p>TODO(Huy) 3.2: lọc theo khoa, lớp, trạng thái.
 * <p>TODO(Huy) 3.3, 3.4, 3.5: ảnh, nhập Excel, xuất Excel.
 */
public class StudentPanel extends CrudPanel<Student> {

    private static final int MIN_AGE = 17;
    private static final int MAX_AGE = 100;

    private final transient StudentDAO studentDAO = new StudentDAO();
    private final transient ClassRoomDAO classRoomDAO = new ClassRoomDAO();

    private final JTextField txtId = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JTextField txtBirth = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtPhone = new JTextField();
    private final JTextField txtAddress = new JTextField();
    private final JComboBox<String> cboGender = new JComboBox<>(new String[] {"Nam", "Nữ", "Khác"});
    private final JComboBox<StudentStatus> cboStatus = new JComboBox<>(StudentStatus.values());
    private final JComboBox<ClassRoom> cboClass = new JComboBox<>();

    public StudentPanel() {
        super("Quản lý sinh viên",
                "Mã SV", "Họ và tên", "Ngày sinh", "Giới tính", "Lớp", "Email", "Số điện thoại", "Trạng thái");
        initUi();
        clearForm();
    }

    /** Nạp lại cả danh sách lớp, vì có thể vừa thêm lớp mới ở màn hình Lớp. */
    @Override
    public void refreshData() {
        try {
            List<ClassRoom> classes = classRoomDAO.search("");
            ClassRoom selected = (ClassRoom) cboClass.getSelectedItem();
            cboClass.removeAllItems();
            classes.forEach(cboClass::addItem);
            selectClass(selected == null ? null : selected.classId());
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);
            return;
        }
        super.refreshData();
    }

    @Override
    protected List<Student> search(String keyword) throws SQLException {
        return studentDAO.search(keyword);
    }

    @Override
    protected Object[] toRow(Student s) {
        return new Object[] {s.studentId(), s.fullName(), s.dateOfBirth(), s.gender(),
                s.classId(), s.email(), s.phone(), s.status()};
    }

    @Override
    protected JComponent createForm() {
        txtBirth.putClientProperty("JTextField.placeholderText", "dd/MM/yyyy");
        JPanel form = new JPanel(new BorderLayout());
        form.setOpaque(false);
        form.add(UiUtil.form(4,
                "Mã sinh viên *", txtId, "Họ và tên *", txtName, "Ngày sinh *", txtBirth, "Giới tính *", cboGender,
                "Lớp *", cboClass, "Trạng thái *", cboStatus, "Email", txtEmail, "Số điện thoại", txtPhone),
                BorderLayout.CENTER);
        form.add(UiUtil.form(1, "Địa chỉ", txtAddress), BorderLayout.SOUTH);
        return form;
    }

    @Override
    protected void fillForm(Student s) {
        txtId.setText(s.studentId());
        txtId.setEditable(false);   // không cho sửa khóa chính
        txtName.setText(s.fullName());
        txtBirth.setText(Validator.DATE_FORMAT.format(s.dateOfBirth()));
        txtEmail.setText(s.email());
        txtPhone.setText(s.phone());
        txtAddress.setText(s.address());
        cboGender.setSelectedItem(s.gender());
        cboStatus.setSelectedItem(s.status());
        selectClass(s.classId());
    }

    @Override
    protected void clearForm() {
        txtId.setEditable(true);
        for (JTextField field : List.of(txtId, txtName, txtBirth, txtEmail, txtPhone, txtAddress)) {
            field.setText("");
            field.putClientProperty("JComponent.outline", null);
        }
        for (JComboBox<?> comboBox : List.of(cboGender, cboClass)) {
            comboBox.setSelectedIndex(-1);
            comboBox.putClientProperty("JComponent.outline", null);
        }
        cboStatus.setSelectedItem(StudentStatus.STUDYING);
    }

    /** Chọn lớp theo mã. Mã null hoặc không còn tồn tại thì để trống. */
    private void selectClass(String classId) {
        UiUtil.selectItem(cboClass, c -> c.classId().equals(classId));
    }

    @Override
    protected Student readForm() throws ValidationException {
        Validator v = new Validator();
        String id = v.code(txtId, "Mã sinh viên", 15);
        String name = v.text(txtName, "Họ và tên", true, 100);
        LocalDate birth = v.date(txtBirth, "Ngày sinh", true);
        if (birth != null) {
            LocalDate today = LocalDate.now();
            v.require(!birth.isAfter(today.minusYears(MIN_AGE)) && !birth.isBefore(today.minusYears(MAX_AGE)),
                    txtBirth, "Ngày sinh không hợp lý, sinh viên phải từ " + MIN_AGE + " đến " + MAX_AGE + " tuổi");
        }
        String gender = v.choice(cboGender, "giới tính");
        ClassRoom classRoom = v.choice(cboClass, "lớp");
        StudentStatus status = v.choice(cboStatus, "trạng thái");
        String email = v.email(txtEmail, "Email", false);
        String phone = v.phone(txtPhone, "Số điện thoại", false);
        String address = v.text(txtAddress, "Địa chỉ", false, 200);
        v.throwIfInvalid();
        return new Student(id, name, gender, birth, email, phone, address, status, classRoom.classId());
    }

    @Override
    protected void insert(Student s) throws SQLException {
        studentDAO.insert(s);
    }

    @Override
    protected boolean update(Student s) throws SQLException {
        return studentDAO.update(s);
    }

    @Override
    protected boolean delete(Student s) throws SQLException {
        return studentDAO.delete(s.studentId());
    }

    @Override
    protected String deleteMessage(Student s) throws SQLException {
        int scores = studentDAO.countScores(s.studentId());
        String warning = scores == 0 ? "" : scores + " dòng điểm của sinh viên này cũng bị xóa. ";
        return "Xóa sinh viên " + s + "?\n" + warning + "Không thể hoàn tác.";
    }

    @Override
    protected boolean canDelete() {
        return Session.isAdmin();
    }
}
