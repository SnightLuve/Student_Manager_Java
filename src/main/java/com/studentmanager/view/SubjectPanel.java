package com.studentmanager.view;

import com.studentmanager.dao.SubjectDAO;
import com.studentmanager.model.Subject;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import com.studentmanager.util.ValidationException;
import com.studentmanager.util.Validator;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JTextField;

/** Quản lý môn học và hệ số điểm thành phần. Chỉ quản trị được thêm, sửa, xóa. */
public class SubjectPanel extends CrudPanel<Subject> {

    private static final int MAX_CREDITS = 10;   // trùng với CHECK trong bảng subjects
    private static final int MAX_WEIGHT = 99;

    private final transient SubjectDAO subjectDAO = new SubjectDAO();

    private final JTextField txtId = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JTextField txtCredits = new JTextField();
    private final JTextField txtAttendance = new JTextField();
    private final JTextField txtMidterm = new JTextField();
    private final JTextField txtFinal = new JTextField();   // chỉ xem, tự tính

    public SubjectPanel() {
        super("Quản lý môn học",
                "Mã môn", "Tên môn học", "Tín chỉ", "Chuyên cần (%)", "Giữa kỳ (%)", "Cuối kỳ (%)");
        initUi();
        clearForm();
    }

    @Override
    protected List<Subject> search(String keyword) throws SQLException {
        return subjectDAO.search(keyword);
    }

    @Override
    protected Object[] toRow(Subject s) {
        return new Object[] {s.subjectId(), s.subjectName(), s.credits(),
                s.attendanceWeight(), s.midtermWeight(), s.finalWeight()};
    }

    @Override
    protected String tableName() {
        return "subjects";
    }

    @Override
    protected String recordId(Subject s) {
        return s.subjectId();
    }

    @Override
    protected JComponent createForm() {
        txtFinal.setEditable(false);
        txtFinal.setFocusable(false);
        UiUtil.onChange(txtAttendance, this::showFinalWeight);
        UiUtil.onChange(txtMidterm, this::showFinalWeight);
        return UiUtil.form(3, "Mã môn *", txtId, "Tên môn học *", txtName, "Số tín chỉ *", txtCredits,
                "Hệ số chuyên cần (%) *", txtAttendance, "Hệ số giữa kỳ (%) *", txtMidterm,
                "Hệ số cuối kỳ (%), tự tính", txtFinal);
    }

    /** Hệ số cuối kỳ là phần còn lại của 100%, cập nhật ngay khi đang gõ. */
    private void showFinalWeight() {
        String attendance = txtAttendance.getText().trim();
        String midterm = txtMidterm.getText().trim();
        String result = "";
        if (attendance.matches("\\d{1,2}") && midterm.matches("\\d{1,2}")) {
            int weight = 100 - Integer.parseInt(attendance) - Integer.parseInt(midterm);
            result = weight > 0 ? String.valueOf(weight) : "";
        }
        txtFinal.setText(result);
    }

    @Override
    protected void fillForm(Subject s) {
        txtId.setText(s.subjectId());
        txtId.setEditable(false);   // không cho sửa khóa chính
        txtName.setText(s.subjectName());
        txtCredits.setText(String.valueOf(s.credits()));
        txtAttendance.setText(String.valueOf(s.attendanceWeight()));
        txtMidterm.setText(String.valueOf(s.midtermWeight()));
    }

    /** Hệ số có sẵn 10 – 30 – 60, giống giá trị mặc định trong bảng subjects. */
    @Override
    protected void clearForm() {
        txtId.setEditable(true);
        for (JTextField field : List.of(txtId, txtName, txtCredits, txtAttendance, txtMidterm)) {
            field.setText("");
            field.putClientProperty("JComponent.outline", null);
        }
        txtAttendance.setText("10");
        txtMidterm.setText("30");
    }

    @Override
    protected Subject readForm() throws ValidationException {
        Validator v = new Validator();
        String id = v.code(txtId, "Mã môn", 10);
        String name = v.text(txtName, "Tên môn học", true, 100);
        Integer credits = v.integer(txtCredits, "Số tín chỉ", 1, MAX_CREDITS);
        Integer attendance = v.integer(txtAttendance, "Hệ số chuyên cần", 0, MAX_WEIGHT);
        Integer midterm = v.integer(txtMidterm, "Hệ số giữa kỳ", 0, MAX_WEIGHT);
        if (attendance != null && midterm != null) {
            v.require(attendance + midterm < 100, txtMidterm,
                    "Tổng hệ số chuyên cần và giữa kỳ phải nhỏ hơn 100, để còn hệ số cho cuối kỳ");
        }
        v.throwIfInvalid();
        return new Subject(id, name, credits, attendance, midterm);
    }

    /** Điểm tổng kết không lưu mà tính từ hệ số, nên đổi hệ số sẽ làm thay đổi cả điểm của các học kỳ cũ. */
    @Override
    protected String saveWarning(Subject before, Subject after) throws SQLException {
        if (before == null || before.credits() == after.credits()
                && before.attendanceWeight() == after.attendanceWeight()
                && before.midtermWeight() == after.midtermWeight()) {
            return null;
        }
        int scores = subjectDAO.countScores(after.subjectId());
        return scores == 0 ? null : "Môn này đã có " + scores + " dòng điểm.\n"
                + "Đổi hệ số hoặc tín chỉ sẽ tính lại điểm tổng kết và điểm trung bình của các dòng đó. Vẫn lưu?";
    }

    @Override
    protected void insert(Subject s) throws SQLException {
        subjectDAO.insert(s);
    }

    @Override
    protected boolean update(Subject s) throws SQLException {
        return subjectDAO.update(s);
    }

    @Override
    protected boolean delete(Subject s) throws SQLException {
        return subjectDAO.delete(s.subjectId());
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
