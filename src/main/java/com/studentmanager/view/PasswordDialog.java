package com.studentmanager.view;

import com.studentmanager.dao.UserDAO;
import com.studentmanager.model.LogAction;
import com.studentmanager.model.User;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.Session;
import com.studentmanager.util.UiUtil;
import com.studentmanager.util.ValidationException;
import com.studentmanager.util.Validator;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Window;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.KeyStroke;

/**
 * Đổi mật khẩu. Đổi cho chính mình thì phải nhập đúng mật khẩu hiện tại,
 * quản trị đặt lại cho người khác thì không cần.
 */
class PasswordDialog extends JDialog {

    private final transient UserDAO userDAO = new UserDAO();
    private final transient User user;
    private final boolean ownPassword;

    private final JPasswordField txtCurrent = createField();
    private final JPasswordField txtNew = createField();
    private final JPasswordField txtConfirm = createField();

    PasswordDialog(Window owner, User user) {
        super(owner, ModalityType.APPLICATION_MODAL);
        this.user = user;
        this.ownPassword = user.userId() == Session.getCurrentUser().userId();
        setTitle(ownPassword ? "Đổi mật khẩu" : "Đặt lại mật khẩu");

        JLabel lblUser = new JLabel("Tài khoản: " + user);
        lblUser.setForeground(UiUtil.MUTED);
        JPanel form = ownPassword
                ? UiUtil.form(1, "Mật khẩu hiện tại *", txtCurrent, "Mật khẩu mới *", txtNew,
                        "Nhập lại mật khẩu mới *", txtConfirm)
                : UiUtil.form(1, "Mật khẩu mới *", txtNew, "Nhập lại mật khẩu mới *", txtConfirm);

        JButton btnSave = UiUtil.primaryButton("Lưu mật khẩu", "key-round", (char) 0);
        JButton btnCancel = UiUtil.button("Hủy", null, (char) 0);
        btnSave.addActionListener(e -> save());
        btnCancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(btnSave);
        buttons.add(btnCancel);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 14, 20));
        content.add(lblUser, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);

        getRootPane().setDefaultButton(btnSave);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setSize(Math.max(getWidth(), 400), getHeight());
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private static JPasswordField createField() {
        JPasswordField field = new JPasswordField();
        field.putClientProperty("FlatLaf.style", "showRevealButton: true");
        return field;
    }

    private void save() {
        char[] current = txtCurrent.getPassword();
        char[] confirm = txtConfirm.getPassword();
        char[] password = null;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));   // băm mật khẩu cố ý chậm để khó dò
        try {
            if (SessionCheck.expired(this)) {
                return;
            }
            password = readNewPassword(current, confirm);
            boolean saved = ownPassword
                    ? userDAO.changePassword(user.userId(), current, password)
                    : userDAO.resetPassword(user.userId(), password);
            if (saved) {
                ActivityLogger.log(ownPassword ? LogAction.CHANGE_PASSWORD : LogAction.RESET_PASSWORD,
                        "users", user.username());
                MessageUtil.info(this, ownPassword ? "Đã đổi mật khẩu. Lần đăng nhập sau hãy dùng mật khẩu mới."
                        : "Đã đặt lại mật khẩu của " + user + ".");
                dispose();
            } else if (ownPassword) {
                txtCurrent.putClientProperty("JComponent.outline", "error");
                MessageUtil.error(this, "Mật khẩu hiện tại không đúng.");
                txtCurrent.setText("");
                txtCurrent.requestFocusInWindow();
            } else {
                MessageUtil.warning(this, "Tài khoản này không còn trong cơ sở dữ liệu.");
                dispose();
            }
        } catch (ValidationException e) {
            MessageUtil.validation(this, e);
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);
        } finally {
            setCursor(Cursor.getDefaultCursor());
            for (char[] secret : new char[][] {current, confirm, password}) {
                if (secret != null) {
                    Arrays.fill(secret, '\0');
                }
            }
        }
    }

    private char[] readNewPassword(char[] current, char[] confirm) throws ValidationException {
        Validator v = new Validator();
        if (ownPassword) {
            txtCurrent.putClientProperty("JComponent.outline", null);
            v.require(current.length > 0, txtCurrent, "Mật khẩu hiện tại không được để trống");
        }
        char[] password = v.newPassword(txtNew, "Mật khẩu mới");
        txtConfirm.putClientProperty("JComponent.outline", null);
        if (password != null) {
            v.require(Arrays.equals(password, confirm), txtConfirm, "Hai lần nhập mật khẩu mới không giống nhau");
            v.require(!ownPassword || !Arrays.equals(password, current), txtNew,
                    "Mật khẩu mới phải khác mật khẩu hiện tại");
        }
        v.throwIfInvalid();
        return password;
    }
}
