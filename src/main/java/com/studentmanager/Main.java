package com.studentmanager;

import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.UiUtil;
import com.studentmanager.view.LoginFrame;
import javax.swing.SwingUtilities;

/** Điểm khởi chạy chương trình. */
public class Main {

    public static void main(String[] args) {
        // Bắt mọi lỗi chưa được xử lý để chương trình không bị tắt đột ngột.
        Thread.setDefaultUncaughtExceptionHandler((thread, ex) -> {
            ex.printStackTrace();
            SwingUtilities.invokeLater(() ->
                    MessageUtil.error(null, "Đã xảy ra lỗi không mong muốn:\n" + ex));
        });

        UiUtil.setupLookAndFeel();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
