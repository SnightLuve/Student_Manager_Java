package com.studentmanager.view;

import com.studentmanager.dao.StatisticsDAO;
import com.studentmanager.model.SemesterGpa;
import java.sql.SQLException;
import java.util.List;

/**
 * Thống kê điểm trung bình học kỳ. Hiện mới xem và tìm kiếm.
 *
 * <p>TODO(Huy) 6.1, 6.2: số liệu tổng quan và biểu đồ.
 * <p>TODO(Sơn) 6.3: danh sách cảnh báo học tập.
 */
public class StatisticsPanel extends CrudPanel<SemesterGpa> {

    private final transient StatisticsDAO statisticsDAO = new StatisticsDAO();

    public StatisticsPanel() {
        super("Thống kê điểm trung bình học kỳ",
                "Mã SV", "Họ và tên", "Lớp", "Học kỳ", "Tín chỉ", "Tín chỉ không đạt", "Điểm TB (thang 4)");
        initUi();
    }

    @Override
    protected List<SemesterGpa> search(String keyword) throws SQLException {
        return statisticsDAO.search(keyword);
    }

    @Override
    protected Object[] toRow(SemesterGpa s) {
        return new Object[] {s.studentId(), s.fullName(), s.classId(), s.semesterName(),
                s.totalCredits(), s.failedCredits(), s.gpa()};
    }
}
