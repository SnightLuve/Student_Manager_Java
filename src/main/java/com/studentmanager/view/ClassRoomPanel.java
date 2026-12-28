package com.studentmanager.view;

import com.studentmanager.dao.ClassRoomDAO;
import com.studentmanager.dao.FacultyDAO;
import com.studentmanager.dao.StudentDAO;
import com.studentmanager.model.ClassRoom;
import com.studentmanager.model.Faculty;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import com.studentmanager.util.ValidationException;
import com.studentmanager.util.Validator;
import java.sql.SQLException;
import java.time.Year;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Quản lý lớp. Chỉ quản trị được thêm, sửa, xóa.
 * Mọi tài khoản xem được danh sách sinh viên của lớp đang chọn.
 */
public class ClassRoomPanel extends CrudPanel<ClassRoom> {

    private static final int MIN_YEAR = 2000;   // trùng với CHECK trong bảng classes

    private final transient ClassRoomDAO classRoomDAO = new ClassRoomDAO();
    private final transient FacultyDAO facultyDAO = new FacultyDAO();
    private final transient StudentDAO studentDAO = new StudentDAO();

    private final JTextField txtId = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JTextField txtYear = new JTextField();
    private final JComboBox<Faculty> cboFaculty = new JComboBox<>();

    public ClassRoomPanel() {
        super("Quản lý lớp", "Mã lớp", "Tên lớp", "Năm nhập học", "Khoa");
        initUi();
    }

    /** Nạp lại cả danh sách khoa, vì có thể vừa thêm khoa mới ở màn hình Khoa. */
    @Override
    public void refreshData() {
        try {
            List<Faculty> faculties = facultyDAO.search("");
            Faculty selected = (Faculty) cboFaculty.getSelectedItem();
            cboFaculty.removeAllItems();
            faculties.forEach(cboFaculty::addItem);
            selectFaculty(selected == null ? null : selected.facultyId());
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);
            return;
        }
        super.refreshData();
    }

    @Override
    protected List<ClassRoom> search(String keyword) throws SQLException {
        return classRoomDAO.search(keyword);
    }

    @Override
    protected Object[] toRow(ClassRoom c) {
        return new Object[] {c.classId(), c.className(), c.courseYear(), c.facultyName()};
    }

    @Override
    protected JComponent createForm() {
        return UiUtil.form(4, "Mã lớp *", txtId, "Tên lớp *", txtName, "Năm nhập học *", txtYear, "Khoa *", cboFaculty);
    }

    @Override
    protected List<JButton> createRowButtons() {
        JButton btnStudents = UiUtil.button("Xem sinh viên", "graduation-cap", 'V');
        btnStudents.addActionListener(e -> showStudents());
        return List.of(btnStudents);
    }

    private void showStudents() {
        ClassRoom classRoom = selectedItem();
        try {
            new ClassStudentsDialog(SwingUtilities.getWindowAncestor(this), classRoom,
                    studentDAO.findByClass(classRoom.classId())).setVisible(true);
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);
        }
    }

    @Override
    protected void fillForm(ClassRoom c) {
        txtId.setText(c.classId());
        txtId.setEditable(false);   // không cho sửa khóa chính
        txtName.setText(c.className());
        txtYear.setText(String.valueOf(c.courseYear()));
        selectFaculty(c.facultyId());
    }

    @Override
    protected void clearForm() {
        txtId.setEditable(true);
        for (JTextField field : List.of(txtId, txtName, txtYear)) {
            field.setText("");
            field.putClientProperty("JComponent.outline", null);
        }
        selectFaculty(null);
        cboFaculty.putClientProperty("JComponent.outline", null);
    }

    /** Chọn khoa theo mã. Mã null hoặc không còn tồn tại thì để trống. */
    private void selectFaculty(String facultyId) {
        cboFaculty.setSelectedIndex(-1);
        for (int i = 0; i < cboFaculty.getItemCount(); i++) {
            if (cboFaculty.getItemAt(i).facultyId().equals(facultyId)) {
                cboFaculty.setSelectedIndex(i);
                return;
            }
        }
    }

    @Override
    protected ClassRoom readForm() throws ValidationException {
        Validator v = new Validator();
        String id = v.code(txtId, "Mã lớp", 15);
        String name = v.text(txtName, "Tên lớp", true, 100);
        Integer year = v.integer(txtYear, "Năm nhập học", MIN_YEAR, Year.now().getValue() + 1);
        Faculty faculty = v.choice(cboFaculty, "khoa");
        v.throwIfInvalid();
        return new ClassRoom(id, name, year, faculty.facultyId(), faculty.facultyName());
    }

    @Override
    protected void insert(ClassRoom c) throws SQLException {
        classRoomDAO.insert(c);
    }

    @Override
    protected boolean update(ClassRoom c) throws SQLException {
        return classRoomDAO.update(c);
    }

    @Override
    protected boolean delete(ClassRoom c) throws SQLException {
        return classRoomDAO.delete(c.classId());
    }

    @Override
    protected boolean canEdit() {
        return Session.isAdmin();
    }

    @Override
    protected boolean canDelete() {
        return Session.isAdmin();
    }
}
