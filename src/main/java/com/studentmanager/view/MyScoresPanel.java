package com.studentmanager.view;

import com.studentmanager.dao.ScoreDAO;
import com.studentmanager.dao.SemesterDAO;
import com.studentmanager.model.Score;
import com.studentmanager.model.Semester;
import com.studentmanager.model.Transcript;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Bảng điểm của sinh viên đang đăng nhập: chỉ xem và tải về dạng PDF.
 * Mã sinh viên luôn lấy từ tài khoản đang đăng nhập, không có chỗ nào để nhập mã của người khác.
 */
public class MyScoresPanel extends CrudPanel<Score> {

    private final transient ScoreDAO scoreDAO = new ScoreDAO();
    private final transient SemesterDAO semesterDAO = new SemesterDAO();

    private final JComboBox<Semester> cboSemester = UiUtil.filterCombo("Tất cả học kỳ");
    private final JLabel lblStudent = new JLabel(" ");
    private final StatCard cumulativeCard = new StatCard("Điểm trung bình tích lũy");
    private final StatCard semesterCard = new StatCard("Điểm trung bình học kỳ");
    private final StatCard creditCard = new StatCard("Tín chỉ đạt");

    private transient Transcript transcript;   // mọi học kỳ, null nếu hồ sơ sinh viên đã bị xóa

    public MyScoresPanel() {
        super("Bảng điểm của tôi", "Học kỳ", "Mã môn", "Môn học", "Tín chỉ",
                "Chuyên cần", "Giữa kỳ", "Cuối kỳ", "Tổng kết", "Điểm chữ", "Thang 4");
        initUi();
    }

    private static String studentId() {
        return Session.getCurrentUser().studentId();
    }

    private String semesterId() {
        Semester semester = (Semester) cboSemester.getSelectedItem();
        return semester == null ? null : semester.semesterId();
    }

    /** Ô lọc chỉ có các học kỳ mà sinh viên này có điểm. */
    @Override
    protected void loadLists() throws SQLException {
        transcript = scoreDAO.findTranscript(studentId(), null).orElse(null);
        Set<String> ids = transcript == null ? Set.of()
                : transcript.scores().stream().map(Score::semesterId).collect(Collectors.toSet());
        UiUtil.setItems(cboSemester, semesterDAO.search("").stream()
                .filter(s -> ids.contains(s.semesterId())).toList(), Semester::semesterId);
    }

    @Override
    protected List<JComboBox<?>> createFilters() {
        return List.of(cboSemester);
    }

    /** Tải đúng học kỳ đang lọc, không lọc thì tải tất cả. */
    @Override
    protected List<JButton> createToolButtons() {
        JButton btnDownload = UiUtil.button("Tải bảng điểm (PDF)", "download", 'P');
        btnDownload.setToolTipText("Tải học kỳ đang chọn, hoặc tất cả học kỳ nếu không lọc");
        btnDownload.addActionListener(e -> TranscriptExporter.export(this, studentId(), semesterId(), null));
        return List.of(btnDownload);
    }

    @Override
    protected JComponent createSummary() {
        lblStudent.setForeground(UiUtil.MUTED);
        JPanel cards = new JPanel(new GridLayout(1, 0, 12, 0));
        cards.add(cumulativeCard);
        cards.add(semesterCard);
        cards.add(creditCard);
        JPanel summary = new JPanel(new BorderLayout(0, 10));
        summary.add(lblStudent, BorderLayout.NORTH);
        summary.add(cards, BorderLayout.CENTER);
        return summary;
    }

    @Override
    protected List<Score> search(String keyword) throws SQLException {
        showSummary();
        return scoreDAO.searchByStudent(studentId(), keyword, semesterId());
    }

    private void showSummary() {
        if (transcript == null) {
            lblStudent.setText("Hồ sơ sinh viên không còn trong hệ thống. Hãy liên hệ phòng giáo vụ.");
            for (StatCard card : List.of(cumulativeCard, semesterCard, creditCard)) {
                card.show("–", "chưa có kết quả nào");
            }
            return;
        }
        lblStudent.setText(transcript.studentId() + " – " + transcript.fullName() + "  ·  Lớp " + transcript.classId()
                + " – " + transcript.className() + "  ·  Khoa " + transcript.facultyName());
        Transcript.Average total = transcript.cumulative();
        showGpa(cumulativeCard, total, "thang 4, môn học lại lấy lần cao nhất");
        creditCard.show(String.valueOf(total.passedCredits()), "trên " + total.credits() + " tín chỉ đã có điểm");
        showSemester();
    }

    /** Học kỳ đang lọc, không lọc thì là học kỳ gần nhất có điểm. */
    private void showSemester() {
        String id = semesterId();
        List<Score> scores = transcript.scores();   // xếp từ học kỳ cũ đến mới
        if (id == null && !scores.isEmpty()) {
            id = scores.get(scores.size() - 1).semesterId();
        }
        String shownId = id;
        List<Score> shown = scores.stream().filter(s -> s.semesterId().equals(shownId)).toList();
        showGpa(semesterCard, Transcript.average(shown), shown.isEmpty() ? "" : shown.get(0).semesterName());
    }

    private static void showGpa(StatCard card, Transcript.Average average, String note) {
        card.show(average.gpa() == null ? "–" : UiUtil.formatDecimal(average.gpa()),
                average.gpa() == null ? "chưa có môn nào đủ điểm" : note);
    }

    @Override
    protected Object[] toRow(Score s) {
        return new Object[] {s.semesterName(), s.subjectId(), s.subjectName(), s.credits(), s.attendanceScore(),
                s.midtermScore(), s.finalScore(), s.totalScore(), s.letterGrade(), s.gradePoint()};
    }
}
