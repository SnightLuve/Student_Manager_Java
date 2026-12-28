package com.studentmanager.view;

import com.studentmanager.dao.FacultyDAO;
import com.studentmanager.dao.SemesterDAO;
import com.studentmanager.dao.StatisticsDAO;
import com.studentmanager.model.Faculty;
import com.studentmanager.model.Semester;
import com.studentmanager.model.SemesterGpa;
import com.studentmanager.model.StatisticsSummary;
import com.studentmanager.util.UiUtil;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Thống kê: số liệu tổng quan và điểm trung bình học kỳ của từng sinh viên.
 * Ô lọc áp dụng cho cả hai phần, từ khóa chỉ áp dụng cho bảng.
 *
 * <p>TODO(Huy) 6.2: biểu đồ.
 * <p>TODO(Sơn) 6.3: danh sách cảnh báo học tập.
 */
public class StatisticsPanel extends CrudPanel<SemesterGpa> {

    private static final Locale VIETNAMESE = Locale.forLanguageTag("vi");   // số thập phân dùng dấu phẩy

    private final transient StatisticsDAO statisticsDAO = new StatisticsDAO();
    private final transient SemesterDAO semesterDAO = new SemesterDAO();
    private final transient FacultyDAO facultyDAO = new FacultyDAO();

    private final JComboBox<Semester> cboSemester = UiUtil.filterCombo("Tất cả học kỳ");
    private final JComboBox<Faculty> cboFaculty = UiUtil.filterCombo("Tất cả khoa");

    private final Card studentCard = new Card("Sinh viên đang học");
    private final Card classCard = new Card("Lớp");
    private final Card passCard = new Card("Tỷ lệ đạt môn");
    private final Card averageCard = new Card("Điểm trung bình môn");

    public StatisticsPanel() {
        super("Thống kê",
                "Mã SV", "Họ và tên", "Lớp", "Học kỳ", "Tín chỉ", "Tín chỉ không đạt", "Điểm TB (thang 4)");
        initUi();
    }

    @Override
    protected void loadLists() throws SQLException {
        UiUtil.setItems(cboSemester, semesterDAO.search(""), Semester::semesterId);
        UiUtil.setItems(cboFaculty, facultyDAO.search(""), Faculty::facultyId);
    }

    @Override
    protected List<JComboBox<?>> createFilters() {
        return List.of(cboSemester, cboFaculty);
    }

    @Override
    protected JComponent createSummary() {
        JPanel panel = new JPanel(new GridLayout(1, 0, 12, 0));
        for (Card card : List.of(studentCard, classCard, passCard, averageCard)) {
            panel.add(card);
        }
        return panel;
    }

    @Override
    protected List<SemesterGpa> search(String keyword) throws SQLException {
        Semester semester = (Semester) cboSemester.getSelectedItem();
        Faculty faculty = (Faculty) cboFaculty.getSelectedItem();
        String semesterId = semester == null ? null : semester.semesterId();
        String facultyId = faculty == null ? null : faculty.facultyId();
        showSummary(statisticsDAO.summary(semesterId, facultyId));
        return statisticsDAO.search(keyword, semesterId, facultyId);
    }

    private void showSummary(StatisticsSummary s) {
        studentCard.show(String.valueOf(s.studying()), "trên tổng số " + s.students() + " sinh viên");
        classCard.show(String.valueOf(s.classes()), "thuộc " + s.faculties() + " khoa");
        if (s.results() == 0) {
            passCard.show("–", "chưa có kết quả nào");
            averageCard.show("–", "chưa có kết quả nào");
        } else {
            passCard.show(String.format(VIETNAMESE, "%.1f%%", 100.0 * s.passed() / s.results()),
                    s.passed() + " trên " + s.results() + " kết quả đạt");
            averageCard.show(String.format(VIETNAMESE, "%.2f", s.averageScore()), "thang 10, từ " + s.results() + " kết quả");
        }
    }

    @Override
    protected Object[] toRow(SemesterGpa s) {
        return new Object[] {s.studentId(), s.fullName(), s.classId(), s.semesterName(),
                s.totalCredits(), s.failedCredits(), s.gpa()};
    }

    /** Ô số liệu: tên, con số lớn và một dòng giải thích. */
    private static final class Card extends JPanel {

        private final JLabel lblValue = new JLabel(" ");
        private final JLabel lblNote = new JLabel(" ");

        Card(String title) {
            super(new GridLayout(0, 1, 0, 2));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UiUtil.BORDER), BorderFactory.createEmptyBorder(8, 14, 8, 14)));
            JLabel lblTitle = new JLabel(title);
            lblTitle.setForeground(UiUtil.MUTED);
            lblNote.setForeground(UiUtil.MUTED);
            lblValue.setFont(lblValue.getFont().deriveFont(Font.BOLD, 24f));
            add(lblTitle);
            add(lblValue);
            add(lblNote);
        }

        void show(String value, String note) {
            lblValue.setText(value);
            lblNote.setText(note);
        }
    }
}
