package com.studentmanager.view;

import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.UiUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Màn hình TẠM THỜI: chỉ hiển thị danh sách (chưa có thêm/sửa/xóa).
 * Dùng cho Lớp, Môn học, Điểm cho đến khi nhóm viết màn hình đầy đủ theo mẫu StudentPanel.
 */
public class ListOnlyPanel extends JPanel implements Refreshable {

    /** Hàm lấy dữ liệu: mỗi phần tử là một dòng của bảng. */
    @FunctionalInterface
    public interface RowLoader {
        List<Object[]> load() throws SQLException;
    }

    private final DefaultTableModel tableModel;
    private final RowLoader loader;
    private final String title;

    public ListOnlyPanel(String title, String[] columns, RowLoader loader) {
        super(new BorderLayout(8, 8));
        this.title = title;
        this.loader = loader;
        this.tableModel = UiUtil.readOnlyModel(columns);

        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JLabel note = new JLabel("TODO: Màn hình " + title.toLowerCase()
                + " mới chỉ hiển thị danh sách. Hãy viết đầy đủ CRUD theo mẫu StudentPanel.");
        note.setForeground(new Color(0xE65100));

        JTable table = new JTable(tableModel);
        UiUtil.setupTable(table, 0);
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createTitledBorder("Danh sách " + title.toLowerCase()));
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        add(note, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void refreshData() {
        try {
            tableModel.setRowCount(0);
            for (Object[] row : loader.load()) {
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            MessageUtil.showDbError(this, ex, "tải danh sách " + title.toLowerCase());
        }
    }
}
