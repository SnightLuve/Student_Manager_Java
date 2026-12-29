package com.studentmanager.view;

import com.studentmanager.dao.FacultyDAO;
import com.studentmanager.model.Faculty;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import com.studentmanager.util.ValidationException;
import com.studentmanager.util.Validator;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JTextField;

/** Quản lý khoa. Đây là màn hình MẪU đầy đủ: các màn hình khác làm theo lớp này. */
public class FacultyPanel extends CrudPanel<Faculty> {

    private final transient FacultyDAO facultyDAO = new FacultyDAO();

    private final JTextField txtId = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JTextField txtPhone = new JTextField();

    public FacultyPanel() {
        super("Quản lý khoa", "Mã khoa", "Tên khoa", "Số điện thoại");
        initUi();
    }

    @Override
    protected List<Faculty> search(String keyword) throws SQLException {
        return facultyDAO.search(keyword);
    }

    @Override
    protected Object[] toRow(Faculty f) {
        return new Object[] {f.facultyId(), f.facultyName(), f.phone()};
    }

    @Override
    protected String tableName() {
        return "faculties";
    }

    @Override
    protected String recordId(Faculty f) {
        return f.facultyId();
    }

    @Override
    protected JComponent createForm() {
        return UiUtil.form(3, "Mã khoa *", txtId, "Tên khoa *", txtName, "Số điện thoại", txtPhone);
    }

    @Override
    protected void fillForm(Faculty f) {
        txtId.setText(f.facultyId());
        txtId.setEditable(false);   // không cho sửa khóa chính
        txtName.setText(f.facultyName());
        txtPhone.setText(f.phone());
    }

    @Override
    protected void clearForm() {
        txtId.setEditable(true);
        for (JTextField field : List.of(txtId, txtName, txtPhone)) {
            field.setText("");
            field.putClientProperty("JComponent.outline", null);
        }
    }

    @Override
    protected Faculty readForm() throws ValidationException {
        Validator v = new Validator();
        Faculty faculty = new Faculty(
                v.code(txtId, "Mã khoa", 10),
                v.text(txtName, "Tên khoa", true, 100),
                v.phone(txtPhone, "Số điện thoại", false));
        v.throwIfInvalid();
        return faculty;
    }

    @Override
    protected void insert(Faculty f) throws SQLException {
        facultyDAO.insert(f);
    }

    @Override
    protected boolean update(Faculty f) throws SQLException {
        return facultyDAO.update(f);
    }

    @Override
    protected boolean delete(Faculty f) throws SQLException {
        return facultyDAO.delete(f.facultyId());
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
