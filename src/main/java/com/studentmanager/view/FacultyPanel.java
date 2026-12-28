package com.studentmanager.view;

import com.studentmanager.dao.FacultyDAO;
import com.studentmanager.model.Faculty;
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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Màn hình quản lý khoa (CRUD đơn giản, chỉ ADMIN được thêm/sửa/xóa). */
public class FacultyPanel extends JPanel implements Refreshable {

    private final JTextField txtId = new JTextField(10);
    private final JTextField txtName = new JTextField(25);
    private final JButton btnAdd = new JButton("Thêm");
    private final JButton btnUpdate = new JButton("Sửa");
    private final JButton btnDelete = new JButton("Xóa");
    private final JButton btnClear = new JButton("Làm mới");
    private final JTextField txtKeyword = new JTextField(20);
    private final JButton btnSearch = new JButton("Tìm kiếm");

    private final DefaultTableModel tableModel = UiUtil.readOnlyModel("Mã khoa", "Tên khoa");
    private final JTable table = new JTable(tableModel);

    private final FacultyDAO facultyDAO = new FacultyDAO();
    private List<Faculty> currentList = new ArrayList<>();

    public FacultyPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        initComponents();
        refreshData();
    }

    private void initComponents() {
        JPanel form = FormHelper.createFormPanel("Thông tin khoa");
        FormHelper.addField(form, 0, 0, "Mã khoa (*):", txtId);
        FormHelper.addField(form, 0, 1, "Tên khoa (*):", txtName);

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
        search.add(new JLabel("Từ khóa (mã, tên):"));
        search.add(txtKeyword);
        search.add(btnSearch);

        UiUtil.setupTable(table, 0);
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createTitledBorder("Danh sách khoa"));
        center.add(search, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        boolean admin = Session.isAdmin();
        btnAdd.setEnabled(admin);
        btnUpdate.setEnabled(admin);
        btnDelete.setEnabled(admin);

        btnAdd.addActionListener(e -> addFaculty());
        btnUpdate.addActionListener(e -> updateFaculty());
        btnDelete.addActionListener(e -> deleteFaculty());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> loadTable());
        txtKeyword.addActionListener(e -> loadTable());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                Faculty f = currentList.get(table.convertRowIndexToModel(table.getSelectedRow()));
                txtId.setText(f.getFacultyId());
                txtName.setText(f.getFacultyName());
                txtId.setEditable(false);
                btnAdd.setEnabled(false);
            }
        });
    }

    @Override
    public void refreshData() {
        txtKeyword.setText("");
        loadTable();
        clearForm();
    }

    private void loadTable() {
        try {
            currentList = facultyDAO.search(txtKeyword.getText().trim());
            tableModel.setRowCount(0);
            for (Faculty f : currentList) {
                tableModel.addRow(new Object[]{f.getFacultyId(), f.getFacultyName()});
            }
        } catch (SQLException ex) {
            MessageUtil.showDbError(this, ex, "tải danh sách khoa");
        }
    }

    private Faculty readForm() throws ValidationException {
        return new Faculty(
                Validator.code(txtId.getText(), "Mã khoa", 10, txtId),
                Validator.required(txtName.getText(), "Tên khoa", 100, txtName));
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        table.clearSelection();
        txtId.setEditable(true);
        btnAdd.setEnabled(Session.isAdmin());
    }

    private void addFaculty() {
        try {
            Faculty f = readForm();
            if (facultyDAO.existsById(f.getFacultyId())) {
                MessageUtil.warning(this, "Mã khoa " + f.getFacultyId() + " đã tồn tại.");
                return;
            }
            facultyDAO.insert(f);
            MessageUtil.info(this, "Thêm khoa thành công.");
            refreshData();
        } catch (ValidationException ex) {
            MessageUtil.showValidation(this, ex);
        } catch (SQLException ex) {
            MessageUtil.showDbError(this, ex, "thêm khoa");
        }
    }

    private void updateFaculty() {
        if (table.getSelectedRow() < 0) {
            MessageUtil.warning(this, "Vui lòng chọn khoa cần sửa.");
            return;
        }
        try {
            facultyDAO.update(readForm());
            MessageUtil.info(this, "Cập nhật khoa thành công.");
            refreshData();
        } catch (ValidationException ex) {
            MessageUtil.showValidation(this, ex);
        } catch (SQLException ex) {
            MessageUtil.showDbError(this, ex, "cập nhật khoa");
        }
    }

    private void deleteFaculty() {
        if (table.getSelectedRow() < 0) {
            MessageUtil.warning(this, "Vui lòng chọn khoa cần xóa.");
            return;
        }
        Faculty f = currentList.get(table.convertRowIndexToModel(table.getSelectedRow()));
        if (!MessageUtil.confirm(this, "Bạn có chắc muốn xóa khoa " + f.getFacultyName() + "?")) {
            return;
        }
        try {
            facultyDAO.delete(f.getFacultyId());
            MessageUtil.info(this, "Đã xóa khoa.");
            refreshData();
        } catch (SQLException ex) {
            // Lỗi 547 (khoa còn lớp) sẽ được dịch thành thông báo dễ hiểu
            MessageUtil.showDbError(this, ex, "xóa khoa");
        }
    }
}
