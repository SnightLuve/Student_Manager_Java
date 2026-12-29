package com.studentmanager.view;

import com.studentmanager.dao.ClassRoomDAO;
import com.studentmanager.dao.FacultyDAO;
import com.studentmanager.dao.StudentDAO;
import com.studentmanager.model.ClassRoom;
import com.studentmanager.model.Faculty;
import com.studentmanager.model.Student;
import com.studentmanager.model.StudentStatus;
import com.studentmanager.util.FileDialogs;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.Session;
import com.studentmanager.util.StudentExcel;
import com.studentmanager.util.UiUtil;
import com.studentmanager.util.ValidationException;
import com.studentmanager.util.Validator;
import java.awt.BorderLayout;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Quản lý sinh viên. Mọi tài khoản được thêm và sửa, chỉ quản trị được xóa.
 */
public class StudentPanel extends CrudPanel<Student> {

    private final transient StudentDAO studentDAO = new StudentDAO();
    private final transient ClassRoomDAO classRoomDAO = new ClassRoomDAO();
    private final transient FacultyDAO facultyDAO = new FacultyDAO();

    private final JTextField txtId = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JTextField txtBirth = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtPhone = new JTextField();
    private final JTextField txtAddress = new JTextField();
    private final JComboBox<String> cboGender = new JComboBox<>(new String[] {"Nam", "Nữ", "Khác"});
    private final JComboBox<StudentStatus> cboStatus = new JComboBox<>(StudentStatus.values());
    private final JComboBox<ClassRoom> cboClass = new JComboBox<>();
    private final PhotoField photoField = new PhotoField();

    private final JComboBox<Faculty> cboFilterFaculty = UiUtil.filterCombo("Tất cả khoa");
    private final JComboBox<ClassRoom> cboFilterClass = UiUtil.filterCombo("Tất cả lớp");
    private final JComboBox<StudentStatus> cboFilterStatus =
            UiUtil.filterCombo("Tất cả trạng thái", StudentStatus.values());

    public StudentPanel() {
        super("Quản lý sinh viên",
                "Mã SV", "Họ và tên", "Ngày sinh", "Giới tính", "Lớp", "Email", "Số điện thoại", "Trạng thái");
        initUi();
        clearForm();
    }

    /** Danh sách khoa, lớp được nạp lại vì có thể vừa thêm mới ở màn hình khác. */
    @Override
    protected void loadLists() throws SQLException {
        List<ClassRoom> classes = classRoomDAO.search("");
        UiUtil.setItems(cboClass, classes, ClassRoom::classId);
        UiUtil.setItems(cboFilterFaculty, facultyDAO.search(""), Faculty::facultyId);
        // Đã chọn khoa thì ô lọc lớp chỉ còn các lớp của khoa đó
        Faculty faculty = (Faculty) cboFilterFaculty.getSelectedItem();
        UiUtil.setItems(cboFilterClass, classes.stream()
                .filter(c -> faculty == null || c.facultyId().equals(faculty.facultyId())).toList(), ClassRoom::classId);
    }

    @Override
    protected List<JComboBox<?>> createFilters() {
        return List.of(cboFilterFaculty, cboFilterClass, cboFilterStatus);
    }

    /** Ai cũng được xuất. Nhập từ Excel thêm nhiều sinh viên một lúc nên chỉ dành cho quản trị. */
    @Override
    protected List<JButton> createToolButtons() {
        JButton btnExport = UiUtil.button("Xuất Excel", null, 'E');
        btnExport.addActionListener(e -> exportExcel());
        if (!Session.isAdmin()) {
            return List.of(btnExport);
        }
        JButton btnImport = UiUtil.button("Nhập Excel", null, 'P');
        btnImport.addActionListener(e -> {
            new ImportStudentsDialog(SwingUtilities.getWindowAncestor(this)).setVisible(true);
            refreshData();
        });
        return List.of(btnImport, btnExport);
    }

    /** Xuất đúng những dòng đang hiện trong bảng, tức là sau khi tìm, lọc và sắp xếp. */
    private void exportExcel() {
        List<Student> students = visibleItems();
        if (students.isEmpty()) {
            MessageUtil.warning(this, "Bảng đang trống, không có sinh viên nào để xuất.");
            return;
        }
        File file = FileDialogs.saveExcel(this, "Xuất danh sách sinh viên", "danh-sach-sinh-vien.xlsx");
        if (file == null) {
            return;
        }
        try {
            if (SessionCheck.expired(this)) {
                return;
            }
            StudentExcel.write(file, students);
            MessageUtil.info(this, "Đã xuất " + students.size() + " sinh viên ra file:\n" + file);
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);
        } catch (IOException e) {
            MessageUtil.fileError(this, e);
        }
    }

    @Override
    protected List<Student> search(String keyword) throws SQLException {
        Faculty faculty = (Faculty) cboFilterFaculty.getSelectedItem();
        ClassRoom classRoom = (ClassRoom) cboFilterClass.getSelectedItem();
        return studentDAO.search(keyword,
                faculty == null ? null : faculty.facultyId(),
                classRoom == null ? null : classRoom.classId(),
                (StudentStatus) cboFilterStatus.getSelectedItem());
    }

    @Override
    protected Object[] toRow(Student s) {
        return new Object[] {s.studentId(), s.fullName(), s.dateOfBirth(), s.gender(),
                s.classId(), s.email(), s.phone(), s.status()};
    }

    @Override
    protected String tableName() {
        return "students";
    }

    @Override
    protected String recordId(Student s) {
        return s.studentId();
    }

    @Override
    protected JComponent createForm() {
        txtBirth.putClientProperty("JTextField.placeholderText", "dd/MM/yyyy");
        JPanel fields = new JPanel(new BorderLayout());
        fields.setOpaque(false);
        fields.add(UiUtil.form(4,
                "Mã sinh viên *", txtId, "Họ và tên *", txtName, "Ngày sinh *", txtBirth, "Giới tính *", cboGender,
                "Lớp *", cboClass, "Trạng thái *", cboStatus, "Email", txtEmail, "Số điện thoại", txtPhone),
                BorderLayout.CENTER);
        fields.add(UiUtil.form(1, "Địa chỉ", txtAddress), BorderLayout.SOUTH);

        JPanel form = new JPanel(new BorderLayout(6, 0));
        form.setOpaque(false);
        form.add(fields, BorderLayout.CENTER);
        form.add(photoField, BorderLayout.EAST);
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
        try {
            photoField.setPhoto(studentDAO.findPhoto(s.studentId()));
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);   // ảnh coi như chưa đổi, nên bấm Sửa không làm mất ảnh cũ
        }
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
        photoField.setPhoto(null);
    }

    /** Chọn lớp theo mã. Mã null hoặc không còn tồn tại thì để trống. */
    private void selectClass(String classId) {
        UiUtil.selectItem(cboClass, c -> c.classId().equals(classId));
    }

    @Override
    protected Student readForm() throws ValidationException {
        Validator v = new Validator();
        String id = v.code(txtId, "Mã sinh viên", Student.MAX_ID);
        String name = v.personName(txtName, "Họ và tên", Student.MAX_NAME);
        LocalDate birth = v.birthDate(txtBirth, "Ngày sinh");
        String gender = v.choice(cboGender, "giới tính");
        ClassRoom classRoom = v.choice(cboClass, "lớp");
        StudentStatus status = v.choice(cboStatus, "trạng thái");
        String email = v.email(txtEmail, "Email", false);
        String phone = v.phone(txtPhone, "Số điện thoại", false);
        String address = v.text(txtAddress, "Địa chỉ", false, Student.MAX_ADDRESS);
        v.throwIfInvalid();
        return new Student(id, name, gender, birth, email, phone, address, status, classRoom.classId());
    }

    @Override
    protected void insert(Student s) throws SQLException {
        studentDAO.insert(s, photoField.getPhoto());
    }

    @Override
    protected boolean update(Student s) throws SQLException {
        return studentDAO.update(s, photoField.isChanged(), photoField.getPhoto());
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
