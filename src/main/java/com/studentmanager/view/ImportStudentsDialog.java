package com.studentmanager.view;

import com.studentmanager.dao.ClassRoomDAO;
import com.studentmanager.dao.StudentDAO;
import com.studentmanager.model.LogAction;
import com.studentmanager.util.FileDialogs;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.StudentExcel;
import com.studentmanager.util.StudentExcel.ImportRow;
import com.studentmanager.util.UiUtil;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Nhập sinh viên từ Excel: chọn file, xem trước và kiểm tra từng dòng, rồi mới lưu.
 * Chỉ lưu được khi mọi dòng đều hợp lệ.
 */
class ImportStudentsDialog extends JDialog {

    private final transient StudentDAO studentDAO = new StudentDAO();
    private final transient ClassRoomDAO classRoomDAO = new ClassRoomDAO();

    private final DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        /** Cột đầu là số dòng, cần kiểu số để sắp xếp đúng. */
        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0 ? Integer.class : Object.class;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel lblResult = new JLabel("Chưa chọn file.");
    private final JButton btnSave = UiUtil.primaryButton("Lưu vào CSDL", "plus", 'L');
    private transient List<ImportRow> rows = List.of();

    ImportStudentsDialog(Window owner) {
        super(owner, "Nhập sinh viên từ Excel", ModalityType.APPLICATION_MODAL);

        model.addColumn("Dòng");
        model.addColumn("Kết quả");
        StudentExcel.COLUMNS.forEach(model::addColumn);
        UiUtil.setupTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);   // nhiều cột nên cho cuộn ngang
        table.setDefaultRenderer(Object.class, new ResultRenderer());
        table.setDefaultRenderer(Integer.class, new ResultRenderer());

        JButton btnTemplate = UiUtil.button("Tải file mẫu", null, 'M');
        JButton btnOpen = UiUtil.button("Chọn file Excel", null, 'C');
        JButton btnClose = UiUtil.button("Đóng", null, (char) 0);
        btnTemplate.addActionListener(e -> saveTemplate());
        btnOpen.addActionListener(e -> openFile());
        btnSave.addActionListener(e -> save());
        btnSave.setEnabled(false);
        btnClose.addActionListener(e -> dispose());

        JLabel lblHint = new JLabel("Nhập danh sách vào file mẫu, rồi chọn file đó để kiểm tra trước khi lưu.");
        lblHint.setForeground(UiUtil.MUTED);
        JPanel top = new JPanel(new BorderLayout());
        top.add(lblHint, BorderLayout.WEST);
        top.add(buttons(btnTemplate, btnOpen), BorderLayout.EAST);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(lblResult, BorderLayout.CENTER);
        bottom.add(buttons(btnSave, btnClose), BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        content.add(top, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);

        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        setSize(960, 520);
        setLocationRelativeTo(owner);
    }

    private static JPanel buttons(JButton... buttons) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        for (JButton button : buttons) {
            panel.add(button);
        }
        return panel;
    }

    private void saveTemplate() {
        File file = FileDialogs.saveExcel(this, "Lưu file mẫu", "mau-nhap-sinh-vien.xlsx");
        if (file == null) {
            return;
        }
        try {
            StudentExcel.writeTemplate(file, classRoomDAO.search(""));
            MessageUtil.info(this, "Đã lưu file mẫu:\n" + file);
        } catch (IOException e) {
            MessageUtil.fileError(this, e);
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);
        }
    }

    private void openFile() {
        File file = FileDialogs.open(this, "Chọn danh sách sinh viên", "Excel (.xlsx, .xls)", "xlsx", "xls");
        if (file == null) {
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            showRows(StudentExcel.read(file, classRoomDAO.search(""), studentDAO.search("", null, null, null)));
        } catch (IOException e) {
            showRows(List.of());
            MessageUtil.error(this, e.getMessage());
        } catch (SQLException e) {
            showRows(List.of());
            MessageUtil.dbError(this, e);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void showRows(List<ImportRow> newRows) {
        rows = newRows;
        model.setRowCount(0);
        for (ImportRow row : rows) {
            List<Object> cells = new ArrayList<>(row.values());
            cells.add(0, row.line());
            cells.add(1, row.errors().isEmpty() ? "Hợp lệ" : String.join("; ", row.errors()));
            model.addRow(cells.toArray());
        }
        UiUtil.fitColumns(table);

        long invalid = rows.stream().filter(row -> !row.errors().isEmpty()).count();
        btnSave.setEnabled(!rows.isEmpty() && invalid == 0);
        lblResult.setForeground(invalid == 0 ? UiUtil.MUTED : UiUtil.ERROR);
        if (rows.isEmpty()) {
            lblResult.setText("Chưa chọn file.");
        } else if (invalid == 0) {
            lblResult.setText("Cả " + rows.size() + " dòng đều hợp lệ, có thể lưu.");
        } else {
            lblResult.setText(invalid + " trong " + rows.size()
                    + " dòng có lỗi. Hãy sửa trong Excel, lưu lại rồi chọn file lần nữa.");
        }
    }

    private void save() {
        try {
            if (SessionCheck.expired(this)) {
                return;
            }
            studentDAO.insertAll(rows.stream().map(ImportRow::student).toList());
            ActivityLogger.log(LogAction.IMPORT, "students", rows.size() + " SV");
            MessageUtil.info(this, "Đã thêm " + rows.size() + " sinh viên.");
            dispose();
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);   // đã rollback, chưa có sinh viên nào được thêm
        }
    }

    /** Dòng có lỗi hiện chữ đỏ. */
    private final class ResultRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focused,
                                                       int row, int column) {
            boolean invalid = !rows.get(t.convertRowIndexToModel(row)).errors().isEmpty();
            setForeground(invalid ? UiUtil.ERROR : null);
            return super.getTableCellRendererComponent(t, value, selected, focused, row, column);
        }
    }
}
