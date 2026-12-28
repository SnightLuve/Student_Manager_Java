package com.studentmanager.view;

import com.studentmanager.model.ClassRoom;
import com.studentmanager.model.Student;
import com.studentmanager.util.UiUtil;
import java.awt.BorderLayout;
import java.awt.Window;
import java.time.LocalDate;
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

/** Danh sách sinh viên của một lớp, chỉ xem. Đóng bằng nút Đóng, Enter hoặc Esc. */
class ClassStudentsDialog extends JDialog {

    private static final String[] COLUMNS =
            {"Mã SV", "Họ và tên", "Ngày sinh", "Giới tính", "Số điện thoại", "Email", "Trạng thái"};
    private static final int DATE_COLUMN = 2;

    ClassStudentsDialog(Window owner, ClassRoom classRoom, List<Student> students) {
        super(owner, "Sinh viên lớp " + classRoom.classId(), ModalityType.APPLICATION_MODAL);

        JTable table = new JTable(createModel(students));
        UiUtil.setupTable(table);
        UiUtil.fitColumns(table);

        JLabel lblCount = new JLabel(students.isEmpty()
                ? "Lớp này chưa có sinh viên" : "Sĩ số: " + students.size() + " sinh viên");
        lblCount.setForeground(UiUtil.MUTED);
        JButton btnClose = new JButton("Đóng");
        btnClose.addActionListener(e -> dispose());

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(lblCount, BorderLayout.WEST);
        bottom.add(btnClose, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        content.add(UiUtil.title(classRoom.className() + " (" + classRoom.classId() + ")"), BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);

        getRootPane().setDefaultButton(btnClose);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        setSize(860, 460);
        setLocationRelativeTo(owner);
    }

    private static DefaultTableModel createModel(List<Student> students) {
        DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return column == DATE_COLUMN ? LocalDate.class : Object.class;
            }
        };
        for (Student s : students) {
            model.addRow(new Object[] {s.studentId(), s.fullName(), s.dateOfBirth(), s.gender(),
                    s.phone(), s.email(), s.status()});
        }
        return model;
    }
}
