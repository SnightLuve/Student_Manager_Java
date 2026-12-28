package com.studentmanager.view;

import com.studentmanager.dao.UserDAO;
import com.studentmanager.model.User;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

/** Màn hình đăng nhập. */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JButton btnLogin = new JButton("Đăng nhập");
    private final JButton btnExit = new JButton("Thoát");

    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        super("Đăng nhập - Quản lý sinh viên");
        setIconImage(UiUtil.appIcon());
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        initComponents();
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        JLabel title = new JLabel("QUẢN LÝ SINH VIÊN", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(UiUtil.PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(20, 20, 6, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.anchor = GridBagConstraints.LINE_END;
        gc.gridx = 0;
        gc.gridy = 0;
        form.add(new JLabel("Tên đăng nhập:"), gc);
        gc.gridy = 1;
        form.add(new JLabel("Mật khẩu:"), gc);
        gc.gridx = 1;
        gc.gridy = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        form.add(txtUsername, gc);
        gc.gridy = 1;
        form.add(txtPassword, gc);

        JPanel buttons = new JPanel();
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        buttons.add(btnLogin);
        buttons.add(btnExit);

        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnLogin); // nhấn Enter để đăng nhập
        btnLogin.addActionListener(e -> doLogin());
        btnExit.addActionListener(e -> System.exit(0));
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty()) {
            MessageUtil.warning(this, "Vui lòng nhập tên đăng nhập.");
            txtUsername.requestFocusInWindow();
            return;
        }
        if (password.isEmpty()) {
            MessageUtil.warning(this, "Vui lòng nhập mật khẩu.");
            txtPassword.requestFocusInWindow();
            return;
        }

        try {
            User user = userDAO.login(username, password);
            if (user == null) {
                MessageUtil.error(this, "Sai tên đăng nhập hoặc mật khẩu.");
                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
                return;
            }
            Session.login(user);
            new MainFrame().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            MessageUtil.showDbError(this, ex, "đăng nhập");
        }
    }
}
