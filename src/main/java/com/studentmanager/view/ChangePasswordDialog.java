package com.studentmanager.view;

import com.studentmanager.dao.UserDAO;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.Session;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

/** Hộp thoại đổi mật khẩu cho người đang đăng nhập. */
public class ChangePasswordDialog extends JDialog {

    private static final int MIN_LENGTH = 6;

    private final JPasswordField txtOld = new JPasswordField(18);
    private final JPasswordField txtNew = new JPasswordField(18);
    private final JPasswordField txtConfirm = new JPasswordField(18);

    public ChangePasswordDialog(Frame owner) {
        super(owner, "Đổi mật khẩu", true);
        JPanel form = FormHelper.createFormPanel("Thông tin mật khẩu");
        FormHelper.addField(form, 0, 0, "Mật khẩu cũ:", txtOld);
        FormHelper.addField(form, 1, 0, "Mật khẩu mới:", txtNew);
        FormHelper.addField(form, 2, 0, "Nhập lại mật khẩu mới:", txtConfirm);

        JButton btnSave = new JButton("Lưu");
        JButton btnCancel = new JButton("Hủy");
        JPanel buttons = new JPanel();
        buttons.add(btnSave);
        buttons.add(btnCancel);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);

        getRootPane().setDefaultButton(btnSave);
        btnSave.addActionListener(e -> save());
        btnCancel.addActionListener(e -> dispose());

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void save() {
        String oldPw = new String(txtOld.getPassword());
        String newPw = new String(txtNew.getPassword());
        String confirm = new String(txtConfirm.getPassword());

        if (oldPw.isEmpty() || newPw.isEmpty() || confirm.isEmpty()) {
            MessageUtil.warning(this, "Vui lòng nhập đầy đủ các ô.");
            return;
        }
        if (newPw.length() < MIN_LENGTH) {
            MessageUtil.warning(this, "Mật khẩu mới phải có ít nhất " + MIN_LENGTH + " ký tự.");
            txtNew.requestFocusInWindow();
            return;
        }
        if (!newPw.equals(confirm)) {
            MessageUtil.warning(this, "Mật khẩu nhập lại không khớp.");
            txtConfirm.requestFocusInWindow();
            return;
        }

        try {
            boolean ok = new UserDAO().changePassword(Session.getCurrentUser().getUserId(), oldPw, newPw);
            if (ok) {
                MessageUtil.info(this, "Đổi mật khẩu thành công.");
                dispose();
            } else {
                MessageUtil.error(this, "Mật khẩu cũ không đúng.");
                txtOld.requestFocusInWindow();
            }
        } catch (SQLException ex) {
            MessageUtil.showDbError(this, ex, "đổi mật khẩu");
        }
    }
}
