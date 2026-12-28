package com.studentmanager.view;

import com.studentmanager.dao.SubjectDAO;
import com.studentmanager.model.Subject;
import java.sql.SQLException;
import java.util.List;

/**
 * Quản lý môn học. Hiện mới xem và tìm kiếm.
 *
 * <p>TODO(Sơn) 4.1: thêm, sửa, xóa theo mẫu FacultyPanel. Tổng hai hệ số phải nhỏ hơn 100.
 */
public class SubjectPanel extends CrudPanel<Subject> {

    private final transient SubjectDAO subjectDAO = new SubjectDAO();

    public SubjectPanel() {
        super("Quản lý môn học",
                "Mã môn", "Tên môn học", "Tín chỉ", "Chuyên cần (%)", "Giữa kỳ (%)", "Cuối kỳ (%)");
        initUi();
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
}
