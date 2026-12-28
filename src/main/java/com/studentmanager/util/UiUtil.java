package com.studentmanager.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Tiện ích giao diện dùng chung: theme, icon, bảng. */
public final class UiUtil {

    public static final Color PRIMARY = new Color(0x1E88E5);

    private UiUtil() {
    }

    /** Cài Look and Feel FlatLaf; nếu lỗi thì dùng Nimbus. */
    public static void setupLookAndFeel() {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            UIManager.put("Component.arc", 8);
            UIManager.put("Button.arc", 8);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.rowHeight", 26);
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception ignored) {
                // dùng Look and Feel mặc định
            }
        }
    }

    /** Icon chương trình: dùng /images/app.png nếu có, nếu không thì tự vẽ. */
    public static Image appIcon() {
        URL url = UiUtil.class.getResource("/images/app.png");
        if (url != null) {
            return new ImageIcon(url).getImage();
        }
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(PRIMARY);
        g.fillRoundRect(0, 0, 64, 64, 16, 16);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        String text = "SV";
        int w = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (64 - w) / 2, 42);
        g.dispose();
        return img;
    }

    /** Tạo model cho JTable không cho sửa trực tiếp trên ô. */
    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Cấu hình chung cho JTable: chọn 1 dòng, không kéo cột, căn giữa các cột chỉ định. */
    public static void setupTable(JTable table, int... centerColumns) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int col : centerColumns) {
            table.getColumnModel().getColumn(col).setCellRenderer(center);
        }
    }
}
