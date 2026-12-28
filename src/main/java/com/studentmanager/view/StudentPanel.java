package com.studentmanager.view;

import com.studentmanager.dao.ClassRoomDAO;
import com.studentmanager.dao.StudentDAO;
import com.studentmanager.model.ClassRoom;
import com.studentmanager.model.Student;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import com.studentmanager.util.ValidationException;
import com.studentmanager.util.Validator;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Màn hình quản lý sinh viên — MÀN HÌNH MẪU ĐẦY ĐỦ:
 * thêm / sửa / xóa / tìm kiếm kết hợp / làm mới / kiểm tra dữ liệu / xử lý lỗi.
 * Các màn hình khác (Lớp, Môn học, Điểm) làm theo cấu trúc của lớp này.
 */
public class StudentPanel extends JPanel implements Refreshable {

    private static final String ALL_CLASSES = "-- Tất cả lớp --";

    // ----- Vùng nhập liệu -----
    private final JTextField txtId = new JTextField(12);
    private final JTextField txtName = new JTextField(20);
    private final JComboBox<String> cboGender = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
    private final JTextField txtDob = new JTextField(10);
    private final JTextField txtEmail = new JTextField(20);
    private final JTextField txtPhone = new JTextField(12);
    private final JTextField txtAddress = new JTextField(20);
    private final JComboBox<ClassRoom> cboClass = new JComboBox<>();

    // ----- Nút lệnh -----
    private final JButton btnAdd = new JButton("Thêm");
    private final JButton btnUpdate = new JButton("Sửa");
    private final JButton btnDelete = new JButton("Xóa");
    private final JButton btnClear = new JButton("Làm mới");

    // ----- Tìm kiếm -----
    private final JTextField txtKeyword = new JTextField(20);
    private final JComboBox<Object> cboFilterClass = new JComboBox<>();
    private final JButton btnSearch = new JButton("Tìm kiếm");
    private final JButton btnShowAll = new JButton("Hiện tất cả");

    // ----- Bảng -----
    private final DefaultTableModel tableModel = UiUtil.readOnlyModel(
            "Mã SV", "Họ tên", "Giới tính", "Ngày sinh", "Email", "Số điện thoại", "Địa chỉ", "Lớp");
    private final JTable table = new JTable(tableModel);

    private final StudentDAO studentDAO = new StudentDAO();
    private final ClassRoomDAO classRoomDAO = new ClassRoomDAO();
    private List<Student> currentList = new ArrayList<>();

    public StudentPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        initComponents();
        initEvents();
        refreshData();
    }

    private void initComponents() {
        txtDob.setToolTipText("Định dạng dd/MM/yyyy, ví dụ 25/07/2005");

        JPanel form = FormHelper.createFormPanel("Thông tin sinh viên");
        FormHelper.addField(form, 0, 0, "Mã sinh viên (*):", txtId);
        FormHelper.addField(form, 0, 1, "Họ tên (*):", txtName);
        FormHelper.addField(form, 1, 0, "Giới tính (*):", cboGender);
        FormHelper.addField(form, 1, 1, "Ngày sinh (*):", txtDob);
        FormHelper.addField(form, 2, 0, "Email:", txtEmail);
        FormHelper.addField(form, 2, 1, "Số điện thoại:", txtPhone);
        FormHelper.addField(form, 3, 0, "Lớp (*):", cboClass);
        FormHelper.addField(form, 3, 1, "Địa chỉ:", txtAddress);

        // Phím tắt Alt + chữ cái
        btnAdd.setMnemonic(KeyEvent.VK_T);
        btnUpdate.setMnemonic(KeyEvent.VK_S);
        btnDelete.setMnemonic(KeyEvent.VK_X);
        btnClear.setMnemonic(KeyEvent.VK_M);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        search.add(new JLabel("Từ khóa (mã, tên, email, SĐT):"));
        search.add(txtKeyword);
        search.add(new JLabel("Lớp:"));
        search.add(cboFilterClass);
        search.add(btnSearch);
        search.add(btnShowAll);

        UiUtil.setupTable(table, 0, 2, 3, 5, 7);
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createTitledBorder("Danh sách sinh viên"));
        center.add(search, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        // Phân quyền: chỉ ADMIN được xóa
        if (!Session.isAdmin()) {
            btnDelete.setEnabled(false);
            btnDelete.setToolTipText("Chỉ quản trị viên được xóa");
        }
    }

    private void initEvents() {
        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> loadTable());
        txtKeyword.addActionListener(e -> loadTable()); // Enter để tìm
        btnShowAll.addActionListener(e -> {
            txtKeyword.setText("");
            cboFilterClass.setSelectedIndex(0);
            loadTable();
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });
    }

    // =================================================================
    //  Tải dữ liệu
    // =================================================================

    @Override
    public void refreshData() {
        loadClasses();
        loadTable();
        clearForm();
    }

    private void loadClasses() {
        try {
            List<ClassRoom> classes = classRoomDAO.findAll();
            cboClass.removeAllItems();
            cboFilterClass.removeAllItems();
            cboFilterClass.addItem(ALL_CLASSES);
            for (ClassRoom c : classes) {
                cboClass.addItem(c);
                cboFilterClass.addItem(c);
            }
        } catch (SQLException ex) {
            MessageUtil.showDbError(this, ex, "tải danh sách lớp");
        }
    }

    private void loadTable() {
        Object filter = cboFilterClass.getSelectedItem();
        String classId = filter instanceof ClassRoom ? ((ClassRoom) filter).getClassId() : null;
        try {
            currentList = studentDAO.search(txtKeyword.getText(), classId);
            tableModel.setRowCount(0);
            for (Student s : currentList) {
                tableModel.addRow(new Object[]{
                        s.getStudentId(), s.getFullName(), s.getGender(),
                        Validator.formatDate(s.getDateOfBirth()), s.getEmail(), s.getPhone(),
                        s.getAddress(), s.getClassId()
                });
            }
            boolean searching = !txtKeyword.getText().isBlank() || classId != null;
            if (currentList.isEmpty() && searching) {
                MessageUtil.info(this, "Không tìm thấy sinh viên phù hợp.");
            }
        } catch (SQLException ex) {
            MessageUtil.showDbError(this, ex, "tải danh sách sinh viên");
        }
    }

    // =================================================================
    //  Form <-> đối tượng
    // =================================================================

    private void fillFormFromSelectedRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        // Bảng có sắp xếp nên phải đổi chỉ số dòng hiển thị sang chỉ số trong model
        Student s = currentList.get(table.convertRowIndexToModel(viewRow));
        txtId.setText(s.getStudentId());
        txtName.setText(s.getFullName());
        cboGender.setSelectedItem(s.getGender());
        txtDob.setText(Validator.formatDate(s.getDateOfBirth()));
        txtEmail.setText(s.getEmail() == null ? "" : s.getEmail());
        txtPhone.setText(s.getPhone() == null ? "" : s.getPhone());
        txtAddress.setText(s.getAddress() == null ? "" : s.getAddress());
        selectClass(s.getClassId());

        txtId.setEditable(false); // không cho sửa khóa chính
        btnAdd.setEnabled(false);
    }

    private void selectClass(String classId) {
        for (int i = 0; i < cboClass.getItemCount(); i++) {
            if (cboClass.getItemAt(i).getClassId().equals(classId)) {
                cboClass.setSelectedIndex(i);
                return;
            }
        }
    }

    /** Đọc và kiểm tra dữ liệu trên form; ném ValidationException nếu không hợp lệ. */
    private Student readForm() throws ValidationException {
        Student s = new Student();
        s.setStudentId(Validator.code(txtId.getText(), "Mã sinh viên", 15, txtId));
        s.setFullName(Validator.required(txtName.getText(), "Họ tên", 100, txtName));
        s.setGender((String) cboGender.getSelectedItem());
        s.setDateOfBirth(Validator.pastDate(txtDob.getText(), "Ngày sinh", txtDob));
        s.setEmail(Validator.email(txtEmail.getText(), txtEmail));
        s.setPhone(Validator.phone(txtPhone.getText(), txtPhone));
        s.setAddress(Validator.optional(txtAddress.getText(), "Địa chỉ", 255, txtAddress));
        ClassRoom c = (ClassRoom) cboClass.getSelectedItem();
        if (c == null) {
            throw new ValidationException("Vui lòng chọn lớp.", cboClass);
        }
        s.setClassId(c.getClassId());
        return s;
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        cboGender.setSelectedIndex(0);
        txtDob.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        if (cboClass.getItemCount() > 0) {
            cboClass.setSelectedIndex(0);
        }
        table.clearSelection();
        txtId.setEditable(true);
        btnAdd.setEnabled(true);
        txtId.requestFocusInWindow();
    }

    // =================================================================
    //  Thêm / Sửa / Xóa
    // =================================================================

    private void addStudent() {
        try {
            Student s = readForm();
            if (studentDAO.existsById(s.getStudentId())) {
                MessageUtil.warning(this, "Mã sinh viên " + s.getStudentId() + " đã tồn tại.");
                txtId.requestFocusInWindow();
                return;
            }
            if (s.getEmail() != null && studentDAO.existsEmail(s.getEmail(), null)) {
                MessageUtil.warning(this, "Email đã được sinh viên khác sử dụng.");
                txtEmail.requestFocusInWindow();
                return;
            }
            studentDAO.insert(s);
            MessageUtil.info(this, "Thêm sinh viên thành công.");
            loadTable();
            clearForm();
        } catch (ValidationException ex) {
            MessageUtil.showValidation(this, ex);
        } catch (SQLException ex) {
            MessageUtil.showDbError(this, ex, "thêm sinh viên");
        }
    }

    private void updateStudent() {
        if (table.getSelectedRow() < 0) {
            MessageUtil.warning(this, "Vui lòng chọn sinh viên cần sửa trong bảng.");
            return;
        }
        try {
            Student s = readForm();
            if (s.getEmail() != null && studentDAO.existsEmail(s.getEmail(), s.getStudentId())) {
                MessageUtil.warning(this, "Email đã được sinh viên khác sử dụng.");
                txtEmail.requestFocusInWindow();
                return;
            }
            if (studentDAO.update(s) == 0) {
                MessageUtil.warning(this, "Không tìm thấy sinh viên để cập nhật (có thể đã bị xóa).");
            } else {
                MessageUtil.info(this, "Cập nhật sinh viên thành công.");
            }
            loadTable();
            clearForm();
        } catch (ValidationException ex) {
            MessageUtil.showValidation(this, ex);
        } catch (SQLException ex) {
            MessageUtil.showDbError(this, ex, "cập nhật sinh viên");
        }
    }

    private void deleteStudent() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            MessageUtil.warning(this, "Vui lòng chọn sinh viên cần xóa trong bảng.");
            return;
        }
        Student s = currentList.get(table.convertRowIndexToModel(viewRow));
        String question = "Bạn có chắc muốn xóa sinh viên " + s.getStudentId() + " - " + s.getFullName()
                + "?\nToàn bộ điểm của sinh viên này cũng sẽ bị xóa.";
        if (!MessageUtil.confirm(this, question)) {
            return;
        }
        try {
            studentDAO.delete(s.getStudentId());
            MessageUtil.info(this, "Đã xóa sinh viên.");
            loadTable();
            clearForm();
        } catch (SQLException ex) {
            MessageUtil.showDbError(this, ex, "xóa sinh viên");
        }
    }
}
