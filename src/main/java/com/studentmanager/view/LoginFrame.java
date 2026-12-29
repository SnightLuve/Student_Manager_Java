package com.studentmanager.view;

import com.studentmanager.dao.UserDAO;
import com.studentmanager.model.LogAction;
import com.studentmanager.model.User;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Cửa sổ đăng nhập. Chỉ mở cửa sổ chính khi đăng nhập đúng. */
public class LoginFrame extends JFrame {

    private final transient UserDAO userDAO = new UserDAO();

    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblError = new JLabel(" ");

    public LoginFrame() {
        super("Đăng nhập – Quản lý sinh viên");
        setIconImages(UiUtil.appIcons());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel header = new JLabel("Quản lý sinh viên", UiUtil.icon("graduation-cap", 44), SwingConstants.CENTER);
        header.setHorizontalTextPosition(SwingConstants.CENTER);
        header.setVerticalTextPosition(SwingConstants.BOTTOM);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 22f));
        header.setForeground(UiUtil.PRIMARY);

        txtPassword.putClientProperty("FlatLaf.style", "showRevealButton: true");
        lblError.setForeground(UiUtil.ERROR);
        lblError.setBorder(BorderFactory.createEmptyBorder(4, 6, 0, 0));

        JButton btnLogin = UiUtil.primaryButton("Đăng nhập", "log-in", (char) 0);
        btnLogin.setPreferredSize(new Dimension(100, 38));
        btnLogin.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin);   // Enter để đăng nhập

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(UiUtil.form(1, "Tên đăng nhập", txtUsername, "Mật khẩu", txtPassword), BorderLayout.NORTH);
        center.add(lblError, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(28, 48, 28, 48));
        content.add(header, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);
        content.add(btnLogin, BorderLayout.SOUTH);
        setContentPane(content);

        setSize(420, 420);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void login() {
        String username = txtUsername.getText().trim();
        char[] password = txtPassword.getPassword();
        if (username.isEmpty() || password.length == 0) {
            lblError.setText("Hãy nhập tên đăng nhập và mật khẩu.");
            return;
        }
        try {
            Optional<User> user = userDAO.authenticate(username, password);
            if (user.isEmpty()) {
                lblError.setText("Sai tên đăng nhập hoặc mật khẩu.");
                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
            } else if (!user.get().active()) {
                lblError.setText("Tài khoản đã bị khóa.");
            } else if (user.get().isStudent() && user.get().studentId() == null) {
                lblError.setText("Tài khoản chưa gắn với hồ sơ sinh viên nào.");
            } else {
                Session.setCurrentUser(user.get());
                ActivityLogger.log(LogAction.LOGIN, null, null);
                new MainFrame().setVisible(true);
                dispose();
            }
        } catch (SQLException e) {
            // Cửa sổ vẫn mở, người dùng sửa cấu hình rồi bấm Đăng nhập để thử lại
            MessageUtil.dbError(this, e);
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
