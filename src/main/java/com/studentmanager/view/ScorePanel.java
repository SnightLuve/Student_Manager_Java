package com.studentmanager.view;

import com.studentmanager.dao.ClassRoomDAO;
import com.studentmanager.dao.ScoreDAO;
import com.studentmanager.dao.SemesterDAO;
import com.studentmanager.dao.StudentDAO;
import com.studentmanager.dao.SubjectDAO;
import com.studentmanager.model.ClassRoom;
import com.studentmanager.model.Score;
import com.studentmanager.model.Semester;
import com.studentmanager.model.Student;
import com.studentmanager.model.StudentStatus;
import com.studentmanager.model.Subject;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import com.studentmanager.util.ValidationException;
import com.studentmanager.util.Validator;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

/**
 * Quản lý điểm: nhập, sửa, xóa, lọc và in phiếu điểm.
 * Mọi tài khoản được nhập và sửa điểm, chỉ quản trị được xóa.
 */
public class ScorePanel extends CrudPanel<Score> {

    private final transient ScoreDAO scoreDAO = new ScoreDAO();
    private final transient StudentDAO studentDAO = new StudentDAO();
    private final transient ClassRoomDAO classRoomDAO = new ClassRoomDAO();
    private final transient SubjectDAO subjectDAO = new SubjectDAO();
    private final transient SemesterDAO semesterDAO = new SemesterDAO();

    private final JTextField txtStudentId = new JTextField();
    private final JTextField txtStudentName = new JTextField();   // chỉ xem, tự hiện theo mã
    private final JComboBox<Subject> cboSubject = new JComboBox<>();
    private final JComboBox<Semester> cboSemester = new JComboBox<>();
    private final JTextField txtAttendance = new JTextField();
    private final JTextField txtMidterm = new JTextField();
    private final JTextField txtFinal = new JTextField();
    private final JTextField txtTotal = new JTextField();         // chỉ xem, tự tính

    private final JComboBox<ClassRoom> cboFilterClass = UiUtil.filterCombo("Tất cả lớp");
    private final JComboBox<Subject> cboFilterSubject = UiUtil.filterCombo("Tất cả môn");
    private final JComboBox<Semester> cboFilterSemester = UiUtil.filterCombo("Tất cả học kỳ");

    private final transient Map<String, Student> students = new HashMap<>();
    private final transient Map<String, Integer> courseYears = new HashMap<>();   // năm nhập học của từng lớp
    private String lastSubjectId;    // môn và học kỳ ở ô lọc trong lần tải trước
    private String lastSemesterId;

    public ScorePanel() {
        super("Quản lý điểm", "Mã SV", "Họ và tên", "Lớp", "Môn học", "Tín chỉ", "Học kỳ",
                "Chuyên cần", "Giữa kỳ", "Cuối kỳ", "Tổng kết", "Điểm chữ");
        initUi();
    }

    // ----- Tìm và lọc -----

    /** Các danh sách được nạp lại vì có thể vừa thêm mới ở màn hình khác. */
    @Override
    protected void loadLists() throws SQLException {
        students.clear();
        studentDAO.search("", null, null, null).forEach(s -> students.put(s.studentId().toUpperCase(), s));
        showStudentName();

        List<Subject> subjects = subjectDAO.search("");
        List<Semester> semesters = semesterDAO.search("");
        UiUtil.setItems(cboSubject, subjects, Subject::subjectId);
        UiUtil.setItems(cboSemester, semesters, Semester::semesterId);
        List<ClassRoom> classes = classRoomDAO.search("");
        courseYears.clear();
        classes.forEach(c -> courseYears.put(c.classId(), c.courseYear()));
        UiUtil.setItems(cboFilterClass, classes, ClassRoom::classId);
        UiUtil.setItems(cboFilterSubject, subjects, Subject::subjectId);
        UiUtil.setItems(cboFilterSemester, semesters, Semester::semesterId);
    }

    @Override
    protected List<JComboBox<?>> createFilters() {
        return List.of(cboFilterClass, cboFilterSubject, cboFilterSemester);
    }

    @Override
    protected List<Score> search(String keyword) throws SQLException {
        ClassRoom classRoom = (ClassRoom) cboFilterClass.getSelectedItem();
        copyFiltersToForm();
        return scoreDAO.search(keyword, classRoom == null ? null : classRoom.classId(),
                filterSubjectId(), filterSemesterId());
    }

    private String filterSubjectId() {
        Subject subject = (Subject) cboFilterSubject.getSelectedItem();
        return subject == null ? null : subject.subjectId();
    }

    private String filterSemesterId() {
        Semester semester = (Semester) cboFilterSemester.getSelectedItem();
        return semester == null ? null : semester.semesterId();
    }

    /**
     * Vừa lọc theo môn, học kỳ nào thì biểu mẫu chọn sẵn môn, học kỳ đó, để nhập điểm liên tiếp cho cả lớp.
     * Đang sửa một dòng thì không đụng đến biểu mẫu.
     */
    private void copyFiltersToForm() {
        if (selectedItem() == null) {
            if (filterSubjectId() != null && !filterSubjectId().equals(lastSubjectId)) {
                selectSubject(filterSubjectId());
            }
            if (filterSemesterId() != null && !filterSemesterId().equals(lastSemesterId)) {
                selectSemester(filterSemesterId());
            }
        }
        lastSubjectId = filterSubjectId();
        lastSemesterId = filterSemesterId();
    }

    @Override
    protected Object[] toRow(Score s) {
        return new Object[] {s.studentId(), s.fullName(), s.classId(), s.subjectName(), s.credits(), s.semesterName(),
                s.attendanceScore(), s.midtermScore(), s.finalScore(), s.totalScore(), s.letterGrade()};
    }

    // ----- Biểu mẫu -----

    @Override
    protected String tableName() {
        return "scores";
    }

    @Override
    protected String recordId(Score s) {
        return s.studentId() + "/" + s.subjectId() + "/" + s.semesterId();
    }

    @Override
    protected JComponent createForm() {
        for (JTextField field : List.of(txtStudentName, txtTotal)) {
            field.setEditable(false);
            field.setFocusable(false);
        }
        for (JTextField field : List.of(txtAttendance, txtMidterm, txtFinal)) {
            field.putClientProperty("JTextField.placeholderText", "Chưa có điểm");
            UiUtil.onChange(field, this::showTotal);
        }
        txtStudentId.putClientProperty("JTextField.placeholderText", "Ví dụ: SV001");
        UiUtil.onChange(txtStudentId, this::showStudentName);
        cboSubject.addActionListener(e -> showTotal());
        return UiUtil.form(4,
                "Mã sinh viên *", txtStudentId, "Họ và tên", txtStudentName,
                "Môn học *", cboSubject, "Học kỳ *", cboSemester,
                "Điểm chuyên cần", txtAttendance, "Điểm giữa kỳ", txtMidterm,
                "Điểm cuối kỳ", txtFinal, "Tổng kết, tự tính", txtTotal);
    }

    private Student findStudent() {
        return students.get(txtStudentId.getText().trim().toUpperCase());
    }

    private void showStudentName() {
        Student student = findStudent();
        txtStudentName.setText(student == null ? "" : student.fullName() + " (" + student.classId() + ")");
    }

    /** Xem trước điểm tổng kết và điểm chữ ngay khi đang gõ. */
    private void showTotal() {
        Subject subject = cboSubject.getItemAt(cboSubject.getSelectedIndex());
        BigDecimal total = subject == null ? null
                : subject.totalScore(parseScore(txtAttendance), parseScore(txtMidterm), parseScore(txtFinal));
        txtTotal.setText(total == null ? "" : UiUtil.formatDecimal(total) + " – " + Score.letterOf(total));
    }

    /** Null nếu trống hoặc chưa hợp lệ. Dùng Validator mới để không tô đỏ ô khi người dùng còn đang gõ. */
    private static BigDecimal parseScore(JTextField field) {
        return new Validator().score(new JTextField(field.getText()), "");
    }

    @Override
    protected void fillForm(Score s) {
        txtStudentId.setText(s.studentId());
        selectSubject(s.subjectId());
        selectSemester(s.semesterId());
        setKeyEditable(false);   // sinh viên, môn, học kỳ là khóa chính nên không cho sửa
        txtAttendance.setText(shorten(s.attendanceScore()));
        txtMidterm.setText(shorten(s.midtermScore()));
        txtFinal.setText(shorten(s.finalScore()));
    }

    /** CSDL trả về 8.50, trên biểu mẫu chỉ cần 8,5. */
    private static String shorten(BigDecimal score) {
        return score == null ? "" : UiUtil.formatDecimal(score.stripTrailingZeros());
    }

    @Override
    protected void clearForm() {
        setKeyEditable(true);
        for (JTextField field : List.of(txtStudentId, txtAttendance, txtMidterm, txtFinal)) {
            field.setText("");
            field.putClientProperty("JComponent.outline", null);
        }
        selectSubject(filterSubjectId());
        selectSemester(filterSemesterId());
        cboSubject.putClientProperty("JComponent.outline", null);
        cboSemester.putClientProperty("JComponent.outline", null);
    }

    private void setKeyEditable(boolean editable) {
        txtStudentId.setEditable(editable);
        cboSubject.setEnabled(editable);
        cboSemester.setEnabled(editable);
    }

    /** Mã null hoặc không còn tồn tại thì để trống. */
    private void selectSubject(String subjectId) {
        UiUtil.selectItem(cboSubject, s -> s.subjectId().equals(subjectId));
    }

    private void selectSemester(String semesterId) {
        UiUtil.selectItem(cboSemester, s -> s.semesterId().equals(semesterId));
    }

    @Override
    protected Score readForm() throws ValidationException {
        Validator v = new Validator();
        String studentId = v.code(txtStudentId, "Mã sinh viên", Student.MAX_ID);
        Student student = findStudent();
        if (studentId != null) {
            v.require(student != null, txtStudentId, "Không có sinh viên với mã " + studentId);
        }
        Subject subject = v.choice(cboSubject, "môn học");
        Semester semester = v.choice(cboSemester, "học kỳ");
        BigDecimal attendance = v.score(txtAttendance, "Điểm chuyên cần");
        BigDecimal midterm = v.score(txtMidterm, "Điểm giữa kỳ");
        BigDecimal finalScore = v.score(txtFinal, "Điểm cuối kỳ");
        v.throwIfInvalid();
        // Ba giá trị cuối do view tính, đọc lại từ CSDL sau khi lưu
        return new Score(student.studentId(), student.fullName(), student.classId(),
                subject.subjectId(), subject.subjectName(), subject.credits(),
                semester.semesterId(), semester.semesterName(), attendance, midterm, finalScore, null, null, null);
    }

    /** Chỉ hỏi lại chứ không chặn, vì có khi phải nhập bù điểm cũ. Sửa dòng điểm đã có thì không hỏi. */
    @Override
    protected String saveWarning(Score before, Score after) {
        if (before != null) {
            return null;
        }
        List<String> warnings = new ArrayList<>();
        StudentStatus status = findStudent().status();
        if (status == StudentStatus.DROPPED || status == StudentStatus.GRADUATED) {
            warnings.add("Sinh viên " + after.fullName() + " đang ở trạng thái: " + status + ".");
        }
        Semester semester = cboSemester.getItemAt(cboSemester.getSelectedIndex());
        Integer courseYear = courseYears.get(after.classId());
        if (courseYear != null && semester.startDate().getYear() < courseYear) {
            warnings.add(semester + " bắt đầu trước năm nhập học của lớp " + after.classId() + " (" + courseYear + ").");
        }
        return warnings.isEmpty() ? null : String.join("\n", warnings) + "\nVẫn lưu điểm?";
    }

    @Override
    protected void insert(Score s) throws SQLException {
        scoreDAO.insert(s);
    }

    @Override
    protected boolean update(Score s) throws SQLException {
        return scoreDAO.update(s);
    }

    @Override
    protected boolean delete(Score s) throws SQLException {
        return scoreDAO.delete(s);
    }

    @Override
    protected boolean canDelete() {
        return Session.isAdmin();
    }

    // ----- In phiếu điểm -----

    @Override
    protected List<JButton> createRowButtons() {
        JButton btnPrint = UiUtil.button("In phiếu điểm", "printer", 'I');
        btnPrint.addActionListener(e -> printTranscript());
        return List.of(btnPrint);
    }

    /** In phiếu điểm của sinh viên ở dòng đang chọn, cho riêng học kỳ đó hoặc cả quá trình học. */
    private void printTranscript() {
        Score score = selectedItem();
        Object[] options = {score.semesterName(), "Tất cả học kỳ", "Hủy"};
        int answer = JOptionPane.showOptionDialog(this,
                "In phiếu điểm của " + score.studentId() + " – " + score.fullName() + " cho:", "In phiếu điểm",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (answer != 0 && answer != 1) {
            return;
        }
        TranscriptExporter.export(this, score.studentId(), answer == 0 ? score.semesterId() : null,
                Session.getCurrentUser().fullName());
    }
}
