package com.studentmanager.view;

import com.studentmanager.dao.SemesterDAO;
import com.studentmanager.model.Semester;
import com.studentmanager.util.Validator;
import java.sql.SQLException;
import java.util.List;

/**
 * Quản lý học kỳ. Hiện mới xem và tìm kiếm.
 *
 * <p>TODO(Sơn) 4.2: thêm, sửa, xóa theo mẫu FacultyPanel. Ngày kết thúc phải sau ngày bắt đầu.
 */
public class SemesterPanel extends CrudPanel<Semester> {

    private final transient SemesterDAO semesterDAO = new SemesterDAO();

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
        return new Object[] {s.semesterId(), s.semesterName(),
                Validator.DATE_FORMAT.format(s.startDate()), Validator.DATE_FORMAT.format(s.endDate())};
    }
}
