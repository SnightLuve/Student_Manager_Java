package com.studentmanager.view;

import com.studentmanager.dao.ClassRoomDAO;
import com.studentmanager.model.ClassRoom;
import java.sql.SQLException;
import java.util.List;

/**
 * Quản lý lớp. Hiện mới xem và tìm kiếm.
 *
 * <p>TODO(Huy) 2.2: thêm, sửa, xóa theo mẫu FacultyPanel, chọn khoa bằng JComboBox.
 * <p>TODO(Huy) 2.3: xem danh sách sinh viên của lớp đang chọn.
 */
public class ClassRoomPanel extends CrudPanel<ClassRoom> {

    private final transient ClassRoomDAO classRoomDAO = new ClassRoomDAO();

    public ClassRoomPanel() {
        super("Quản lý lớp",
                "Mã lớp", "Tên lớp", "Năm nhập học", "Khoa");
        initUi();
    }

    @Override
    protected List<ClassRoom> search(String keyword) throws SQLException {
        return classRoomDAO.search(keyword);
    }

    @Override
    protected Object[] toRow(ClassRoom s) {
        return new Object[] {s.classId(), s.className(), s.courseYear(), s.facultyName()};
    }
}
