package com.studentmanager.view;

import com.studentmanager.dao.BackupDAO;
import com.studentmanager.model.Backup;
import com.studentmanager.model.LogAction;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.UiUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/** Sao lưu CSDL và phục hồi từ một bản sao lưu cũ. Chỉ dành cho quản trị. */
class BackupDialog extends JDialog {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final transient BackupDAO backupDAO = new BackupDAO();
    private final transient Runnable afterRestore;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"Thời gian", "Tên file", "Dung lượng", "Ghi chú"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel lblStatus = new JLabel(" ");
    private final JProgressBar progress = new JProgressBar();
    private final JButton btnBackup = UiUtil.primaryButton("Sao lưu ngay", "plus", 'S');
    private final JButton btnRestore = UiUtil.button("Phục hồi", "refresh-cw", 'P');
    private final JButton btnClose = UiUtil.button("Đóng", null, (char) 0);
    private transient List<Backup> backups = List.of();
    private boolean busy;

    /** @param afterRestore việc cần làm sau khi phục hồi xong, vì tài khoản đang đăng nhập có thể đã thay đổi */
    BackupDialog(Window owner, Runnable afterRestore) {
        super(owner, "Sao lưu và phục hồi dữ liệu", ModalityType.APPLICATION_MODAL);
        this.afterRestore = afterRestore;

        UiUtil.setupTable(table);
        table.setRowSorter(null);   // luôn xếp mới nhất trước
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        btnBackup.addActionListener(e -> backup());
        btnRestore.addActionListener(e -> restore());
        btnClose.addActionListener(e -> dispose());
        progress.setIndeterminate(true);
        lblStatus.setForeground(UiUtil.MUTED);

        JLabel lblHint = new JLabel("File sao lưu nằm trong thư mục sao lưu của SQL Server. Chọn một dòng để phục hồi.");
        lblHint.setForeground(UiUtil.MUTED);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(btnBackup);
        buttons.add(btnRestore);
        buttons.add(btnClose);
        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.add(progress, BorderLayout.NORTH);
        bottom.add(lblStatus, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        content.add(lblHint, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);
        setSize(820, 460);
        setLocationRelativeTo(owner);

        loadBackups();
    }

    private void loadBackups() {
        runInBackground("Đang đọc danh sách sao lưu…", backupDAO::findAll, this::showBackups, () -> { });
    }

    /** Kiểm tra trước khi sao lưu hoặc phục hồi. */
    private boolean sessionExpired() {
        try {
            return SessionCheck.expired(this);
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);
            return true;
        }
    }

    private void backup() {
        if (sessionExpired()) {
            return;
        }
        runInBackground("Đang sao lưu…", () -> backupDAO.backup("Sao lưu thủ công"), file -> {
            ActivityLogger.log(LogAction.BACKUP, null, file);
            MessageUtil.info(this, "Đã sao lưu ra file " + file + "\ntrong thư mục sao lưu của SQL Server.");
            loadBackups();
        }, () -> { });
    }

    private void restore() {
        if (sessionExpired()) {
            return;
        }
        Backup backup = backups.get(table.getSelectedRow());
        Object[] options = {"Phục hồi", "Hủy"};
        int answer = JOptionPane.showOptionDialog(this,
                "Đưa toàn bộ dữ liệu về lúc " + TIME.format(backup.createdAt()) + "?\n"
                        + "Mọi thay đổi sau thời điểm đó sẽ mất, và những người đang dùng chương trình bị ngắt kết nối.\n"
                        + "Dữ liệu hiện tại được tự động sao lưu trước khi phục hồi.",
                "Xác nhận phục hồi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]);
        if (answer != 0) {
            return;
        }
        runInBackground("Đang phục hồi…", () -> {
            backupDAO.restore(backup);
            return null;
        }, result -> {
            // Ghi sau khi phục hồi, vì nhật ký ghi trước đó đã bị thay bằng nhật ký trong bản sao lưu
            ActivityLogger.log(LogAction.RESTORE, null, backup.fileName());
            MessageUtil.info(this, "Đã phục hồi dữ liệu. Hãy đăng nhập lại.");
            dispose();
            afterRestore.run();
        }, this::loadBackups);   // bản sao lưu tự động có thể đã được tạo trước khi bị lỗi
    }

    /**
     * Chạy lệnh gọi CSDL ở luồng nền để cửa sổ không bị treo.
     *
     * @param afterSuccess nhận kết quả và chạy trên luồng giao diện, chỉ khi lệnh thành công
     * @param afterFailure chạy trên luồng giao diện, sau khi đã báo lỗi
     */
    private <R> void runInBackground(String status, Callable<R> task, Consumer<R> afterSuccess, Runnable afterFailure) {
        setBusy(true, status);
        new SwingWorker<R, Void>() {
            @Override
            protected R doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                try {
                    R result = get();
                    setBusy(false, " ");
                    afterSuccess.accept(result);
                } catch (ExecutionException e) {
                    setBusy(false, " ");
                    if (e.getCause() instanceof SQLException sqlException) {
                        MessageUtil.dbError(BackupDialog.this, sqlException);
                        afterFailure.run();
                    } else {
                        throw new IllegalStateException(e.getCause());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void showBackups(List<Backup> newBackups) {
        backups = newBackups;
        model.setRowCount(0);
        for (Backup b : backups) {
            model.addRow(new Object[] {TIME.format(b.createdAt()), b.fileName(),
                    String.format("%.1f MB", b.size() / 1024.0 / 1024.0).replace('.', ','), b.note()});
        }
        UiUtil.fitColumns(table);
        lblStatus.setText(backups.isEmpty() ? "Chưa có bản sao lưu nào." : "Có " + backups.size() + " bản sao lưu.");
    }

    /** Đang chạy thì khóa các nút và không cho đóng cửa sổ. */
    private void setBusy(boolean busy, String status) {
        this.busy = busy;
        lblStatus.setText(status);
        progress.setVisible(busy);
        table.setEnabled(!busy);
        setDefaultCloseOperation(busy ? DO_NOTHING_ON_CLOSE : DISPOSE_ON_CLOSE);
        updateButtons();
    }

    private void updateButtons() {
        btnBackup.setEnabled(!busy);
        btnRestore.setEnabled(!busy && table.getSelectedRow() >= 0);
        btnClose.setEnabled(!busy);
    }
}
