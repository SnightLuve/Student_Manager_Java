package com.studentmanager.view;

import java.awt.GridBagConstraints;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Hỗ trợ dựng vùng nhập liệu dạng lưới (nhãn - ô nhập) bằng GridBagLayout. */
final class FormHelper {

    private FormHelper() {
    }

    static JPanel createFormPanel(String title) {
        JPanel panel = new JPanel(new java.awt.GridBagLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(4, 8, 8, 8)));
        return panel;
    }

    /**
     * Thêm một cặp (nhãn, ô nhập) vào ô lưới.
     *
     * @param row  dòng (0, 1, 2...)
     * @param pair cột cặp (0 = cặp bên trái, 1 = cặp bên phải, ...)
     */
    static void addField(JPanel panel, int row, int pair, String label, JComponent field) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.gridy = row;

        gc.gridx = pair * 2;
        gc.anchor = GridBagConstraints.LINE_END;
        panel.add(new JLabel(label), gc);

        gc.gridx = pair * 2 + 1;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.LINE_START;
        panel.add(field, gc);
    }
}
