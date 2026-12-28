package com.studentmanager.view;

import com.studentmanager.dao.ClassRoomDAO;
import com.studentmanager.dao.ScoreDAO;
import com.studentmanager.dao.SubjectDAO;
import com.studentmanager.model.ClassRoom;
import com.studentmanager.model.Score;
import com.studentmanager.model.Subject;
import com.studentmanager.model.User;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

/** Cửa sổ chính: menu, toolbar, các tab quản lý và thanh trạng thái. */
public class MainFrame extends JFrame {

    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame() {
        super("Hệ thống quản lý sinh viên");
        setIconImage(UiUtil.appIcon());
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApp();
            }
        });

        initTabs();
        initMenuAndToolbar();
        add(tabs, BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        setMinimumSize(new Dimension(900, 600));
        setSize(1150, 720);
        setLocationRelativeTo(null);
    }

    private void initTabs() {
        tabs.addTab("Sinh viên", new StudentPanel());
        tabs.addTab("Khoa", new FacultyPanel());
        tabs.addTab("Lớp", new ListOnlyPanel("Lớp",
                new String[]{"Mã lớp", "Tên lớp", "Khóa", "Khoa"},
                () -> {
                    List<Object[]> rows = new ArrayList<>();
                    for (ClassRoom c : new ClassRoomDAO().findAll()) {
                        rows.add(new Object[]{c.getClassId(), c.getClassName(), c.getCourseYear(), c.getFacultyName()});
                    }
                    return rows;
                }));
        tabs.addTab("Môn học", new ListOnlyPanel("Môn học",
                new String[]{"Mã môn", "Tên môn", "Số tín chỉ"},
                () -> {
                    List<Object[]> rows = new ArrayList<>();
                    for (Subject s : new SubjectDAO().findAll()) {
                        rows.add(new Object[]{s.getSubjectId(), s.getSubjectName(), s.getCredits()});
                    }
                    return rows;
                }));
        tabs.addTab("Điểm", new ListOnlyPanel("Điểm",
                new String[]{"Mã SV", "Họ tên", "Mã môn", "Tên môn", "Học kỳ", "Điểm"},
                () -> {
                    List<Object[]> rows = new ArrayList<>();
                    for (Score s : new ScoreDAO().findAll()) {
                        rows.add(new Object[]{s.getStudentId(), s.getStudentName(), s.getSubjectId(),
                                s.getSubjectName(), s.getSemester(), s.getScore()});
                    }
                    return rows;
                }));
    }

    private void initMenuAndToolbar() {
        // ----- Các hành động dùng chung cho menu và toolbar -----
        Action changePassword = action("Đổi mật khẩu", null,
                e -> new ChangePasswordDialog(this).setVisible(true));
        Action logout = action("Đăng xuất", KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK),
                e -> logout());
        Action exit = action("Thoát", KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK),
                e -> exitApp());
        Action refresh = action("Làm mới dữ liệu", KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0),
                e -> refreshCurrentTab());
        Action about = action("Giới thiệu", KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0),
                e -> MessageUtil.info(this, "Hệ thống quản lý sinh viên\nBài tập lớn học phần Công nghệ Java\n"
                        + "Java Swing + JDBC + SQL Server"));

        // ----- Menu -----
        JMenuBar menuBar = new JMenuBar();

        JMenu mnuSystem = new JMenu("Hệ thống");
        mnuSystem.setMnemonic(KeyEvent.VK_H);
        mnuSystem.add(new JMenuItem(changePassword));
        mnuSystem.add(new JMenuItem(logout));
        mnuSystem.addSeparator();
        mnuSystem.add(new JMenuItem(exit));

        JMenu mnuManage = new JMenu("Quản lý");
        mnuManage.setMnemonic(KeyEvent.VK_Q);
        for (int i = 0; i < tabs.getTabCount(); i++) {
            final int index = i;
            // Ctrl+1 .. Ctrl+5 để chuyển nhanh giữa các tab
            mnuManage.add(new JMenuItem(action(tabs.getTitleAt(i),
                    KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, InputEvent.CTRL_DOWN_MASK),
                    e -> tabs.setSelectedIndex(index))));
        }
        mnuManage.addSeparator();
        mnuManage.add(new JMenuItem(refresh));

        JMenu mnuHelp = new JMenu("Trợ giúp");
        mnuHelp.setMnemonic(KeyEvent.VK_T);
        mnuHelp.add(new JMenuItem(about));

        menuBar.add(mnuSystem);
        menuBar.add(mnuManage);
        menuBar.add(mnuHelp);
        setJMenuBar(menuBar);

        // ----- Toolbar -----
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        for (int i = 0; i < tabs.getTabCount(); i++) {
            final int index = i;
            toolBar.add(action(tabs.getTitleAt(i), null, e -> tabs.setSelectedIndex(index)));
        }
        toolBar.addSeparator();
        toolBar.add(refresh);
        toolBar.add(changePassword);
        toolBar.add(logout);
        add(toolBar, BorderLayout.NORTH);
    }

    private Component createStatusBar() {
        User user = Session.getCurrentUser();
        String role = user.isAdmin() ? "Quản trị viên" : "Người dùng";
        JLabel status = new JLabel("Đăng nhập: " + user.getFullName() + " (" + user.getUsername() + ")  |  Quyền: "
                + role + "  |  F5: làm mới  •  Ctrl+1..5: chuyển tab  •  Alt+T/S/X/M: Thêm/Sửa/Xóa/Làm mới");
        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return status;
    }

    private void refreshCurrentTab() {
        Component c = tabs.getSelectedComponent();
        if (c instanceof Refreshable) {
            ((Refreshable) c).refreshData();
        }
    }

    private void logout() {
        if (MessageUtil.confirm(this, "Bạn có muốn đăng xuất?")) {
            Session.logout();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    private void exitApp() {
        if (MessageUtil.confirm(this, "Bạn có muốn thoát chương trình?")) {
            System.exit(0);
        }
    }

    /** Tạo Action có tên, phím tắt và xử lý sự kiện. */
    private static Action action(String name, KeyStroke key, java.util.function.Consumer<ActionEvent> handler) {
        AbstractAction a = new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent e) {
                handler.accept(e);
            }
        };
        if (key != null) {
            a.putValue(Action.ACCELERATOR_KEY, key);
        }
        return a;
    }
}
