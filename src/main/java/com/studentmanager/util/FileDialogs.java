package com.studentmanager.util;

import java.awt.Component;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Hộp thoại chọn file. Lần sau mở lại đúng thư mục vừa dùng. */
public final class FileDialogs {

    private static File lastFolder;

    private FileDialogs() {
    }

    /** @return file cần mở, null nếu người dùng bấm Hủy */
    public static File open(Component parent, String title, String fileType, String... extensions) {
        return show(createChooser(title, fileType, extensions), parent, "Chọn");
    }

    /** @return nơi lưu file .xlsx, null nếu người dùng bấm Hủy hoặc không muốn ghi đè */
    public static File saveExcel(Component parent, String title, String suggestedName) {
        return save(parent, title, suggestedName, "Excel (.xlsx)", "xlsx");
    }

    /** @return nơi lưu file .pdf, null nếu người dùng bấm Hủy hoặc không muốn ghi đè */
    public static File savePdf(Component parent, String title, String suggestedName) {
        return save(parent, title, suggestedName, "PDF (.pdf)", "pdf");
    }

    private static File save(Component parent, String title, String suggestedName, String fileType, String extension) {
        JFileChooser chooser = createChooser(title, fileType, extension);
        chooser.setSelectedFile(new File(chooser.getCurrentDirectory(), suggestedName));
        File file = show(chooser, parent, "Lưu");
        if (file != null && !file.getName().toLowerCase().endsWith("." + extension)) {
            file = new File(file.getPath() + "." + extension);
        }
        if (file != null && file.exists()) {
            Object[] options = {"Ghi đè", "Hủy"};
            int answer = JOptionPane.showOptionDialog(parent, "File " + file.getName() + " đã có. Ghi đè lên file cũ?",
                    title, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]);
            return answer == 0 ? file : null;
        }
        return file;
    }

    private static JFileChooser createChooser(String title, String fileType, String... extensions) {
        JFileChooser chooser = new JFileChooser(lastFolder);
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter(fileType, extensions));
        return chooser;
    }

    private static File show(JFileChooser chooser, Component parent, String approveText) {
        if (chooser.showDialog(parent, approveText) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        lastFolder = chooser.getCurrentDirectory();
        return chooser.getSelectedFile();
    }
}
