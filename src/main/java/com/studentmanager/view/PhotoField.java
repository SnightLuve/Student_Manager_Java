package com.studentmanager.view;

import com.studentmanager.util.ImageUtil;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.UiUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Ô ảnh trong biểu mẫu: khung xem trước, nút Chọn ảnh và nút bỏ ảnh. Ảnh chỉ được lưu khi bấm Thêm hoặc Sửa. */
class PhotoField extends JPanel {

    private final JButton btnChoose = UiUtil.button("Chọn ảnh", null, 'A');
    private final JButton btnRemove = UiUtil.button("", "trash-2", (char) 0);
    private final Preview preview = new Preview();
    private transient JFileChooser chooser;

    private byte[] photo;
    private boolean changed;

    PhotoField() {
        super(new BorderLayout(0, 6));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 6, 4, 6));

        btnChoose.setMargin(new Insets(4, 8, 4, 8));
        btnRemove.setMargin(new Insets(4, 6, 4, 6));
        btnRemove.setToolTipText("Bỏ ảnh");
        btnChoose.addActionListener(e -> choose());
        btnRemove.addActionListener(e -> change(null));

        JPanel buttons = new JPanel(new BorderLayout(4, 0));
        buttons.setOpaque(false);
        buttons.add(btnChoose, BorderLayout.CENTER);
        buttons.add(btnRemove, BorderLayout.EAST);
        add(preview, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setPhoto(null);
    }

    /** Hiện ảnh đang có trong CSDL, null nếu chưa có ảnh. */
    void setPhoto(byte[] photo) {
        this.photo = photo;
        changed = false;
        preview.show(photo);
        btnRemove.setEnabled(photo != null);
    }

    byte[] getPhoto() {
        return photo;
    }

    /** Người dùng đã chọn ảnh khác hoặc bỏ ảnh, từ lần {@link #setPhoto} gần nhất. */
    boolean isChanged() {
        return changed;
    }

    private void change(byte[] newPhoto) {
        setPhoto(newPhoto);
        changed = true;
    }

    private void choose() {
        if (chooser == null) {   // dùng lại để lần sau mở đúng thư mục vừa chọn
            chooser = new JFileChooser();
            chooser.setDialogTitle("Chọn ảnh sinh viên");
            chooser.setFileFilter(new FileNameExtensionFilter("Ảnh JPG, PNG", "jpg", "jpeg", "png"));
        }
        if (chooser.showDialog(this, "Chọn") != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            change(ImageUtil.readPhoto(chooser.getSelectedFile()));
        } catch (IOException e) {
            MessageUtil.error(this, e.getMessage());
        }
    }

    /** Vẽ ảnh vừa khung, giữ đúng tỷ lệ. */
    private static final class Preview extends JComponent {

        private transient BufferedImage image;
        private String text;

        Preview() {
            setPreferredSize(new Dimension(120, 140));
            setBorder(BorderFactory.createLineBorder(UiUtil.BORDER));
        }

        void show(byte[] photo) {
            image = null;
            text = "Chưa có ảnh";
            if (photo != null) {
                try {
                    image = ImageIO.read(new ByteArrayInputStream(photo));
                } catch (IOException e) {
                    image = null;
                }
                text = image == null ? "Ảnh bị hỏng" : "";
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, getWidth(), getHeight());
            if (image != null) {
                double scale = Math.min((double) getWidth() / image.getWidth(), (double) getHeight() / image.getHeight());
                int width = (int) Math.round(image.getWidth() * scale);
                int height = (int) Math.round(image.getHeight() * scale);
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.drawImage(image, (getWidth() - width) / 2, (getHeight() - height) / 2, width, height, null);
            } else {
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setColor(UiUtil.MUTED);
                g.setFont(getFont());
                FontMetrics metrics = g.getFontMetrics();
                g.drawString(text, (getWidth() - metrics.stringWidth(text)) / 2,
                        (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
            }
            g.dispose();
        }
    }
}
