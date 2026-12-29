package com.studentmanager.view;

import com.studentmanager.model.AcademicWarning;
import com.studentmanager.util.UiUtil;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.math.BigDecimal;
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
import javax.swing.table.DefaultTableModel;

/** Danh sách sinh viên bị cảnh báo học tập, chỉ xem. Đóng bằng nút Đóng, Enter hoặc Esc. */
class AcademicWarningDialog extends JDialog {

    private static final String[] COLUMNS = {"Mã SV", "Họ và tên", "Lớp", "Học kỳ", "Điểm TB (thang 4)",
            "Ngưỡng", "Tín chỉ không đạt", "Lần cảnh báo"};
    private static final Class<?>[] TYPES = {String.class, String.class, String.class, String.class,
            BigDecimal.class, BigDecimal.class, Integer.class, Integer.class};

    /** @param scope bộ lọc đang áp dụng, để người xem biết danh sách này của học kỳ và khoa nào */
    AcademicWarningDialog(Window owner, String scope, List<AcademicWarning> warnings) {
        super(owner, "Cảnh báo học tập", ModalityType.APPLICATION_MODAL);

        JTable table = new JTable(createModel(warnings));
        UiUtil.setupTable(table);
        UiUtil.fitColumns(table);

        JLabel lblRule = new JLabel("Điểm trung bình học kỳ dưới 0,80 ở học kỳ đầu, hoặc dưới 1,00 ở các học kỳ sau. "
                + "Không tính sinh viên đã tốt nghiệp, thôi học.");
        lblRule.setForeground(UiUtil.MUTED);
        JPanel header = new JPanel(new GridLayout(0, 1, 0, 6));
        header.add(UiUtil.title(scope));
        header.add(lblRule);

        long students = warnings.stream().map(AcademicWarning::studentId).distinct().count();
        JLabel lblCount = new JLabel(warnings.isEmpty() ? "Không có sinh viên nào bị cảnh báo"
                : warnings.size() + " lượt cảnh báo của " + students + " sinh viên");
        lblCount.setForeground(UiUtil.MUTED);
        JButton btnClose = new JButton("Đóng");
        btnClose.addActionListener(e -> dispose());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(lblCount, BorderLayout.WEST);
        bottom.add(btnClose, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        content.add(header, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);

        getRootPane().setDefaultButton(btnClose);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        setSize(940, 460);
        setLocationRelativeTo(owner);
    }

    private static DefaultTableModel createModel(List<AcademicWarning> warnings) {
        DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return TYPES[column];
            }
        };
        for (AcademicWarning w : warnings) {
            model.addRow(new Object[] {w.studentId(), w.fullName(), w.classId(), w.semesterName(),
                    w.gpa(), w.threshold(), w.failedCredits(), w.warningNumber()});
        }
        return model;
    }
}
