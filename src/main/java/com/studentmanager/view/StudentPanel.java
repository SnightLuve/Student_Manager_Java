package com.studentmanager.view;

import com.studentmanager.dao.StudentDAO;
import com.studentmanager.model.Student;
import com.studentmanager.util.Validator;
import java.sql.SQLException;
import java.util.List;

/**
 * Quản lý sinh viên. Hiện mới xem và tìm kiếm.
 *
 * <p>TODO(Huy) 3.1: thêm, sửa, xóa theo mẫu FacultyPanel. Kiểm tra đủ 17 tuổi;
 * hộp xác nhận xóa phải nêu số dòng điểm sẽ mất.
 * <p>TODO(Huy) 3.2: lọc theo khoa, lớp, trạng thái.
 * <p>TODO(Huy) 3.3, 3.4, 3.5: ảnh, nhập Excel, xuất Excel.
 */
public class StudentPanel extends CrudPanel<Student> {

    private final transient StudentDAO studentDAO = new StudentDAO();

    public StudentPanel() {
        super("Quản lý sinh viên",
                "Mã SV", "Họ và tên", "Ngày sinh", "Giới tính", "Lớp", "Email", "Số điện thoại", "Trạng thái");
        initUi();
    }

    @Override
    protected List<Student> search(String keyword) throws SQLException {
        return studentDAO.search(keyword);
    }

    @Override
    protected Object[] toRow(Student s) {
        return new Object[] {s.studentId(), s.fullName(), Validator.DATE_FORMAT.format(s.dateOfBirth()), s.gender(),
                s.classId(), s.email(), s.phone(), s.status()};
    }
}
