package com.studentmanager.util;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.text.JTextComponent;

/** Màu sắc, icon và các thành phần giao diện dùng chung. */
public final class UiUtil {

    public static final Color PRIMARY = new Color(0x1F4E79);
    public static final Color BORDER = new Color(0xD5DDE5);
    public static final Color MUTED = new Color(0x5B6B7A);
    public static final Color ERROR = new Color(0xB3261E);

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final Color SELECTION = new Color(0xCFE0F0);

    private UiUtil() {
    }

    public static void setupTheme() {
        FlatLightLaf.setup();
        UIManager.put("Component.arc", 6);
        UIManager.put("Button.arc", 6);
        UIManager.put("TabbedPane.selectedBackground", new Color(0xDCE8F3));
        UIManager.put("TitlePane.unifiedBackground", false);
        UIManager.put("TitlePane.background", PRIMARY);
        UIManager.put("TitlePane.inactiveBackground", PRIMARY);
        UIManager.put("TitlePane.foreground", Color.WHITE);
        UIManager.put("TitlePane.inactiveForeground", Color.WHITE);
        UIManager.put("TitlePane.menuBarEmbedded", false);
        UIManager.put("FileChooser.cancelButtonText", "Hủy");
        UIManager.put("FileChooser.lookInLabelText", "Thư mục:");
        UIManager.put("FileChooser.fileNameLabelText", "Tên file:");
        UIManager.put("FileChooser.filesOfTypeLabelText", "Loại file:");
        UIManager.put("Table.cellMargins", new Insets(2, 8, 2, 8));
        UIManager.put("Table.selectionBackground", SELECTION);
        UIManager.put("Table.selectionForeground", Color.BLACK);
        UIManager.put("Table.selectionInactiveBackground", SELECTION);
        UIManager.put("Table.selectionInactiveForeground", Color.BLACK);
    }

    /** Icon SVG trong resources/images, ví dụ icon("plus", 16). */
    public static Icon icon(String name, int size) {
        return new FlatSVGIcon("images/" + name + ".svg", size, size);
    }

    public static List<Image> appIcons() {
        return List.of(16, 32, 48).stream()
                .map(size -> new FlatSVGIcon("images/graduation-cap-white.svg", size, size).getImage())
                .toList();
    }

    /** @param iconName null nếu nút chỉ có chữ */
    public static JButton button(String text, String iconName, char mnemonic) {
        JButton button = new JButton(text, iconName == null ? null : icon(iconName, 16));
        button.setMargin(new Insets(6, 12, 6, 12));
        if (mnemonic != 0) {
            button.setMnemonic(mnemonic);
        }
        return button;
    }

    /** Nút chính của màn hình, nền xanh chữ trắng. */
    public static JButton primaryButton(String text, String iconName, char mnemonic) {
        JButton button = button(text, iconName + "-white", mnemonic);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        return button;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 22f));
        label.setForeground(PRIMARY);
        return label;
    }

    /**
     * Biểu mẫu dạng lưới, nhãn nằm trên ô nhập.
     *
     * @param columns số cột
     * @param labelsAndFields lần lượt: nhãn, ô nhập, nhãn, ô nhập...
     */
    public static JPanel form(int columns, Object... labelsAndFields) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        for (int i = 0; i < labelsAndFields.length / 2; i++) {
            JLabel label = new JLabel((String) labelsAndFields[2 * i]);
            JComponent field = (JComponent) labelsAndFields[2 * i + 1];
            label.setLabelFor(field);
            field.setPreferredSize(new Dimension(120, 32));
            c.gridx = i % columns;
            c.gridy = i / columns * 2;
            c.insets = new Insets(6, 6, 2, 6);
            panel.add(label, c);
            c.gridy++;
            c.insets = new Insets(0, 6, 4, 6);
            panel.add(field, c);
        }
        return panel;
    }

    /** Chạy action mỗi khi nội dung ô nhập thay đổi, kể cả khi thay đổi bằng setText. */
    public static void onChange(JTextComponent field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }

    /** Số thập phân với dấu phẩy theo cách viết tiếng Việt. Null thì trả về chuỗi rỗng. */
    public static String formatDecimal(BigDecimal value) {
        return value == null ? "" : value.toPlainString().replace('.', ',');
    }

    /** Chọn mục đầu tiên thỏa điều kiện, không có thì bỏ chọn. */
    public static <E> void selectItem(JComboBox<E> comboBox, Predicate<E> condition) {
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            if (condition.test(comboBox.getItemAt(i))) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }
        comboBox.setSelectedIndex(-1);
    }

    /** Ô lọc: dòng đầu là null, nghĩa là không lọc và hiện chữ allText, ví dụ "Tất cả khoa". */
    @SafeVarargs
    public static <E> JComboBox<E> filterCombo(String allText, E... items) {
        JComboBox<E> comboBox = new JComboBox<>() {
            /** Swing trả về -1 khi mục đang chọn là null, làm phím mũi tên không qua được dòng đầu. */
            @Override
            public int getSelectedIndex() {
                return getSelectedItem() == null && getItemCount() > 0 ? 0 : super.getSelectedIndex();
            }
        };
        comboBox.addItem(null);
        for (E item : items) {
            comboBox.addItem(item);
        }
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focused) {
                return super.getListCellRendererComponent(list, value == null ? allText : value, index, selected, focused);
            }
        });
        comboBox.setPreferredSize(new Dimension(150, 32));
        return comboBox;
    }

    /**
     * Thay danh sách của JComboBox, giữ nguyên mục đang chọn nếu mục đó vẫn còn.
     *
     * @param id lấy mã của một mục, vì tên có thể vừa được sửa ở màn hình khác
     */
    public static <E> void setItems(JComboBox<E> comboBox, List<E> items, Function<E, String> id) {
        E selected = comboBox.getItemAt(comboBox.getSelectedIndex());
        String selectedId = selected == null ? null : id.apply(selected);
        boolean isFilter = comboBox.getItemCount() > 0 && comboBox.getItemAt(0) == null;
        comboBox.removeAllItems();
        if (isFilter) {
            comboBox.addItem(null);
        }
        items.forEach(comboBox::addItem);
        selectItem(comboBox, item -> item != null && id.apply(item).equals(selectedId));
    }

    public static void setupTable(JTable table) {
        table.setRowHeight(30);
        table.setShowHorizontalLines(true);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getFont().deriveFont(Font.BOLD));
        // Số căn phải để dễ so sánh
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        table.setDefaultRenderer(Number.class, right);
        // Điểm hiện với dấu phẩy thập phân theo cách viết tiếng Việt
        DefaultTableCellRenderer decimal = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(formatDecimal((BigDecimal) value));
            }
        };
        decimal.setHorizontalAlignment(SwingConstants.RIGHT);
        table.setDefaultRenderer(BigDecimal.class, decimal);
        // Ô chứa LocalDate hiện dạng dd/MM/yyyy nhưng vẫn sắp xếp đúng theo ngày
        table.setDefaultRenderer(LocalDate.class, new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? "" : Validator.DATE_FORMAT.format((LocalDate) value));
            }
        });
        table.setDefaultRenderer(LocalDateTime.class, new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? "" : DATE_TIME.format((LocalDateTime) value));
            }
        });
    }

    /** Chia độ rộng cột theo nội dung dài nhất, để tên và email không bị cắt. */
    public static void fitColumns(JTable table) {
        for (int column = 0; column < table.getColumnCount(); column++) {
            TableColumn tableColumn = table.getColumnModel().getColumn(column);
            int width = table.getTableHeader().getDefaultRenderer()
                    .getTableCellRendererComponent(table, tableColumn.getHeaderValue(), false, false, -1, column)
                    .getPreferredSize().width;
            for (int row = 0; row < table.getRowCount(); row++) {
                width = Math.max(width, table.prepareRenderer(table.getCellRenderer(row, column), row, column)
                        .getPreferredSize().width);
            }
            tableColumn.setPreferredWidth(width + 8);
        }
    }
}
