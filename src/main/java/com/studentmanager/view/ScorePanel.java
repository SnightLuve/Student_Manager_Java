package com.studentmanager.view;

import com.studentmanager.dao.ScoreDAO;
import com.studentmanager.model.Score;
import java.sql.SQLException;
import java.util.List;

/**
 * Quản lý điểm. Hiện mới xem và tìm kiếm.
 *
 * <p>TODO(Sơn) 5.1: nhập, sửa, xóa điểm theo mẫu FacultyPanel, dùng Validator.score.
 * <p>TODO(Sơn) 5.3: lọc theo lớp, môn, học kỳ.
 * <p>TODO(Sơn) 5.4: in phiếu điểm PDF.
 */
public class ScorePanel extends CrudPanel<Score> {

    private final transient ScoreDAO scoreDAO = new ScoreDAO();

    public ScorePanel() {
        super("Quản lý điểm",
                "Mã SV", "Họ và tên", "Môn học", "Tín chỉ", "Học kỳ", "Chuyên cần", "Giữa kỳ", "Cuối kỳ", "Tổng kết", "Điểm chữ");
        initUi();
    }

    @Override
    protected List<Score> search(String keyword) throws SQLException {
        return scoreDAO.search(keyword);
    }

    @Override
    protected Object[] toRow(Score s) {
        return new Object[] {s.studentId(), s.fullName(), s.subjectName(), s.credits(), s.semesterName(),
                s.attendanceScore(), s.midtermScore(), s.finalScore(), s.totalScore(), s.letterGrade()};
    }
}
