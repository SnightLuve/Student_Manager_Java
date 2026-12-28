package com.studentmanager;

import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.UiUtil;
import com.studentmanager.view.LoginFrame;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;

/** Điểm khởi chạy chương trình. */
public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        // Lỗi ngoài dự kiến thì báo cho người dùng, chương trình không tắt đột ngột
        Thread.setDefaultUncaughtExceptionHandler((thread, e) -> {
            LOGGER.log(Level.SEVERE, "Lỗi ngoài dự kiến", e);
            SwingUtilities.invokeLater(() -> MessageUtil.error(null, "Có lỗi ngoài dự kiến: " + e.getMessage()));
        });
        // Sắp xếp theo thứ tự chữ cái tiếng Việt (Đ sau D), kể cả khi Windows dùng tiếng Anh
        Locale.setDefault(Locale.forLanguageTag("vi-VN"));
        SwingUtilities.invokeLater(() -> {
            UiUtil.setupTheme();
            new LoginFrame().setVisible(true);
        });
    }
}
