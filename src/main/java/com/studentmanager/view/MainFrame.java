package com.studentmanager.view;

import com.studentmanager.model.LogAction;
import com.studentmanager.model.User;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;

/** Cửa sổ chính: menu, các màn hình ở bên trái và thanh trạng thái. */
public class MainFrame extends JFrame {

    private final JTabbedPane tabs = new JTabbedPane(JTabbedPane.LEFT);
    private final JMenu mnuGoTo = new JMenu("Màn hình");
    private final JLabel lblUser = new JLabel();

    public MainFrame() {
        super("Quản lý sinh viên");
        setIconImages(UiUtil.appIcons());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        tabs.putClientProperty("JTabbedPane.tabAlignment", "leading");
        tabs.putClientProperty("JTabbedPane.tabHeight", 44);
        tabs.putClientProperty("JTabbedPane.minimumTabWidth", 160);

        initTabs();
        setJMenuBar(createMenuBar());
        add(tabs, BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        tabs.addChangeListener(e -> refreshCurrentTab());
        refreshCurrentTab();

        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
    }

    /** Thêm màn hình mới ở đây. Ctrl+1, Ctrl+2... tự gán theo thứ tự. */
    private void initTabs() {
        if (Session.getCurrentUser().isStudent()) {
            addTab("Bảng điểm", "clipboard-list", new MyScoresPanel());   // sinh viên chỉ có màn hình này
            return;
        }
        addTab("Sinh viên", "graduation-cap", new StudentPanel());
        addTab("Khoa", "building-2", new FacultyPanel());
        addTab("Lớp", "users", new ClassRoomPanel());
        addTab("Môn học", "book-open", new SubjectPanel());
        addTab("Học kỳ", "calendar", new SemesterPanel());
        addTab("Điểm", "clipboard-list", new ScorePanel());
        addTab("Thống kê", "chart-column", new StatisticsPanel());
        if (Session.isAdmin()) {
            addTab("Tài khoản", "user-cog", new UserPanel());
            addTab("Nhật ký", "history", new ActivityLogPanel());
        }
    }

    private void addTab(String title, String iconName, JPanel panel) {
        int index = tabs.getTabCount();
        tabs.addTab(title, UiUtil.icon(iconName, 20), panel);
        mnuGoTo.add(menuItem(title, "ctrl " + (index + 1), () -> tabs.setSelectedIndex(index)));
    }

    private JMenuBar createMenuBar() {
        JMenu mnuSystem = new JMenu("Hệ thống");
        mnuSystem.add(menuItem("Tải lại dữ liệu", "F5", this::refreshCurrentTab));
        mnuSystem.add(menuItem("Đổi mật khẩu", "ctrl D",
                () -> new PasswordDialog(this, Session.getCurrentUser()).setVisible(true)));
        if (Session.isAdmin()) {
            mnuSystem.add(menuItem("Sao lưu và phục hồi", "ctrl B",
                    () -> new BackupDialog(this, this::openLogin).setVisible(true)));
        }
        mnuSystem.addSeparator();
        mnuSystem.add(menuItem("Đăng xuất", "ctrl L", this::logout));
        mnuSystem.add(menuItem("Thoát", "ctrl Q", this::exit));

        JMenu mnuHelp = new JMenu("Trợ giúp");
        mnuHelp.add(menuItem("Giới thiệu", "F1", () -> MessageUtil.info(this,
                "Quản lý sinh viên\nBài tập lớn học phần Công nghệ Java\nNhóm: Huy, Đỗ Minh Sơn")));

        mnuSystem.setMnemonic(KeyEvent.VK_H);
        mnuGoTo.setMnemonic(KeyEvent.VK_N);
        mnuHelp.setMnemonic(KeyEvent.VK_G);
        JMenuBar bar = new JMenuBar();
        bar.add(mnuSystem);
        bar.add(mnuGoTo);
        bar.add(mnuHelp);
        return bar;
    }

    private static JMenuItem menuItem(String text, String shortcut, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        item.setAccelerator(KeyStroke.getKeyStroke(shortcut));
        item.addActionListener(e -> action.run());
        return item;
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiUtil.BORDER),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        bar.add(lblUser, BorderLayout.WEST);
        return bar;
    }

    private void refreshCurrentTab() {
        if (tabs.getSelectedComponent() instanceof Refreshable panel) {
            panel.refreshData();
        }
        User user = Session.getCurrentUser();
        if (user != null) {   // null nếu tài khoản vừa bị khóa và đã quay về màn hình đăng nhập
            // Đặt sau khi tải lại, vì họ tên có thể vừa được sửa
            lblUser.setText("Đăng nhập: " + user.fullName() + " (" + user.role() + ")");
        }
    }

    private void logout() {
        ActivityLogger.log(LogAction.LOGOUT, null, null);
        openLogin();
    }

    /** Đóng cửa sổ chính và quay về màn hình đăng nhập. */
    void openLogin() {
        Session.setCurrentUser(null);
        new LoginFrame().setVisible(true);
        dispose();
    }

    private void exit() {
        dispose();
        System.exit(0);
    }
}
