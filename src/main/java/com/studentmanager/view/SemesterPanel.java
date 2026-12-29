package com.studentmanager.view;

import com.studentmanager.dao.SemesterDAO;
import com.studentmanager.model.Semester;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import com.studentmanager.util.ValidationException;
import com.studentmanager.util.Validator;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JTextField;

/** Quản lý học kỳ. Chỉ quản trị được thêm, sửa, xóa. */
public class SemesterPanel extends CrudPanel<Semester> {

    private static final int MIN_YEAR = 2000;      // cùng mốc với năm nhập học của lớp
    private static final int YEARS_AHEAD = 5;

    private final transient SemesterDAO semesterDAO = new SemesterDAO();

    private final JTextField txtId = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JTextField txtStart = new JTextField();
    private final JTextField txtEnd = new JTextField();

    public SemesterPanel() {
        super("Quản lý học kỳ",
                "Mã học kỳ", "Tên học kỳ", "Ngày bắt đầu", "Ngày kết thúc");
        initUi();
    }

    @Override
    protected List<Semester> search(String keyword) throws SQLException {
        return semesterDAO.search(keyword);
    }

    @Override
    protected Object[] toRow(Semester s) {
        return new Object[] {s.semesterId(), s.semesterName(), s.startDate(), s.endDate()};
    }

    @Override
    protected String tableName() {
        return "semesters";
    }

    @Override
    protected String recordId(Semester s) {
        return s.semesterId();
    }

    @Override
    protected JComponent createForm() {
        txtId.putClientProperty("JTextField.placeholderText", "Ví dụ: 2026-2");
        txtStart.putClientProperty("JTextField.placeholderText", "dd/MM/yyyy");
        txtEnd.putClientProperty("JTextField.placeholderText", "dd/MM/yyyy");
        return UiUtil.form(4, "Mã học kỳ *", txtId, "Tên học kỳ *", txtName,
                "Ngày bắt đầu *", txtStart, "Ngày kết thúc *", txtEnd);
    }

    @Override
    protected void fillForm(Semester s) {
        txtId.setText(s.semesterId());
        txtId.setEditable(false);   // không cho sửa khóa chính
        txtName.setText(s.semesterName());
        txtStart.setText(Validator.DATE_FORMAT.format(s.startDate()));
        txtEnd.setText(Validator.DATE_FORMAT.format(s.endDate()));
    }

    @Override
    protected void clearForm() {
        txtId.setEditable(true);
        for (JTextField field : List.of(txtId, txtName, txtStart, txtEnd)) {
            field.setText("");
            field.putClientProperty("JComponent.outline", null);
        }
    }

    @Override
    protected Semester readForm() throws ValidationException {
        Validator v = new Validator();
        String id = v.code(txtId, "Mã học kỳ", 10);
        String name = v.text(txtName, "Tên học kỳ", true, 50);
        LocalDate start = v.date(txtStart, "Ngày bắt đầu", true);
        LocalDate end = v.date(txtEnd, "Ngày kết thúc", true);
        if (start != null) {
            int maxYear = LocalDate.now().getYear() + YEARS_AHEAD;
            v.require(start.getYear() >= MIN_YEAR && start.getYear() <= maxYear, txtStart,
                    "Ngày bắt đầu phải từ năm " + MIN_YEAR + " đến năm " + maxYear);
        }
        if (start != null && end != null) {
            v.require(end.isAfter(start), txtEnd, "Ngày kết thúc phải sau ngày bắt đầu");
            v.require(!end.isAfter(start.plusYears(1)), txtEnd, "Học kỳ không được dài quá 1 năm");
        }
        v.throwIfInvalid();
        return new Semester(id, name, start, end);
    }

    /** Hai học kỳ trùng thời gian làm sai thứ tự học kỳ, kéo theo sai cảnh báo học tập. */
    private void checkOverlap(Semester s) throws SQLException, ValidationException {
        Semester other = semesterDAO.findOverlap(s).orElse(null);
        Validator v = new Validator();
        if (other != null) {
            String message = "Thời gian trùng với " + other + " ("
                    + Validator.DATE_FORMAT.format(other.startDate()) + " – "
                    + Validator.DATE_FORMAT.format(other.endDate()) + ")";
            v.require(false, txtStart, message);
            txtEnd.putClientProperty("JComponent.outline", "error");
        }
        v.throwIfInvalid();
    }

    @Override
    protected void insert(Semester s) throws SQLException, ValidationException {
        checkOverlap(s);
        semesterDAO.insert(s);
    }

    @Override
    protected boolean update(Semester s) throws SQLException, ValidationException {
        checkOverlap(s);
        return semesterDAO.update(s);
    }

    @Override
    protected boolean delete(Semester s) throws SQLException {
        return semesterDAO.delete(s.semesterId());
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
