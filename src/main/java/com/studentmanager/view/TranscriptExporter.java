package com.studentmanager.view;

import com.studentmanager.dao.ScoreDAO;
import com.studentmanager.model.Transcript;
import com.studentmanager.util.FileDialogs;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.TranscriptPdf;
import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;
import javax.swing.JOptionPane;

/** Lưu phiếu điểm ra file PDF, dùng chung cho màn hình Điểm và màn hình của sinh viên. */
final class TranscriptExporter {

    private TranscriptExporter() {
    }

    /**
     * Đọc điểm mới nhất từ CSDL, hỏi nơi lưu, ghi file rồi hỏi có mở luôn không.
     *
     * @param semesterId null thì lấy mọi học kỳ
     * @param preparedBy người lập phiếu, null nếu sinh viên tự tải
     */
    static void export(Component parent, String studentId, String semesterId, String preparedBy) {
        try {
            if (SessionCheck.expired(parent)) {
                return;
            }
            Optional<Transcript> transcript = new ScoreDAO().findTranscript(studentId, semesterId);
            if (transcript.isEmpty() || transcript.get().scores().isEmpty()) {
                MessageUtil.warning(parent, "Chưa có điểm nào trong cơ sở dữ liệu để đưa vào phiếu điểm.");
                return;
            }
            String name = "phieu-diem-" + studentId + (semesterId == null ? "" : "-" + semesterId) + ".pdf";
            File file = FileDialogs.savePdf(parent, "Lưu phiếu điểm", name);
            if (file != null) {
                TranscriptPdf.write(file, transcript.get(), preparedBy);
                offerToOpen(parent, file);
            }
        } catch (SQLException e) {
            MessageUtil.dbError(parent, e);
        } catch (IOException e) {
            MessageUtil.fileError(parent, e);
        }
    }

    /** Mở bằng chương trình đọc PDF của máy, người dùng xem và in từ đó. */
    private static void offerToOpen(Component parent, File file) {
        Object[] options = {"Mở file", "Đóng"};
        int answer = JOptionPane.showOptionDialog(parent, "Đã lưu phiếu điểm:\n" + file, "Thông báo",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
        if (answer != 0) {
            return;
        }
        try {
            Desktop.getDesktop().open(file);
        } catch (IOException | UnsupportedOperationException e) {
            MessageUtil.warning(parent, "Máy này chưa có chương trình mở file PDF. File đã được lưu tại:\n" + file);
        }
    }
}
