package com.studentmanager.view;

import com.studentmanager.util.UiUtil;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;

/** Ô số liệu: tên, con số lớn và một dòng giải thích. */
class StatCard extends JPanel {

    static final Border CARD_BORDER = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiUtil.BORDER), BorderFactory.createEmptyBorder(8, 14, 8, 14));

    private final JLabel lblValue = new JLabel(" ");
    private final JLabel lblNote = new JLabel(" ");

    StatCard(String title) {
        super(new GridLayout(0, 1, 0, 2));
        setBackground(Color.WHITE);
        setBorder(CARD_BORDER);
        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(UiUtil.MUTED);
        lblNote.setForeground(UiUtil.MUTED);
        lblValue.setFont(lblValue.getFont().deriveFont(Font.BOLD, 24f));
        add(lblTitle);
        add(lblValue);
        add(lblNote);
    }

    void show(String value, String note) {
        lblValue.setText(value);
        lblNote.setText(note);
    }
}
