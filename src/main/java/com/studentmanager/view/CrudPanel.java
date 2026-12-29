package com.studentmanager.view;

import com.studentmanager.model.LogAction;
import com.studentmanager.util.MessageUtil;
import com.studentmanager.util.UiUtil;
import com.studentmanager.util.ValidationException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.text.JTextComponent;

/**
 * Khung chung cho các màn hình quản lý: biểu mẫu ở trên, nút lệnh và ô tìm kiếm ở giữa, JTable ở dưới.
 *
 * <p>Lớp con chỉ cần cho biết các cột và cách đọc dữ liệu. Muốn có thêm, sửa, xóa thì ghi đè
 * {@link #createForm()} cùng các hàm trong phần "Biểu mẫu", xem {@link FacultyPanel}.
 *
 * <p>Lớp con phải gọi {@link #initUi()} ở CUỐI hàm tạo, vì lúc đó các ô nhập của nó mới được tạo xong.
 *
 * @param <T> kiểu dữ liệu của một dòng
 */
public abstract class CrudPanel<T> extends JPanel implements Refreshable {

    private final String title;
    private final transient Rows rows;
    private final JTable table;
    private final JTextField txtKeyword = new JTextField(22);
    private final JLabel lblCount = new JLabel(" ");
    private final JLabel lblHint = new JLabel(" ");

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private transient List<JButton> rowButtons = List.of();
    private transient List<JComboBox<?>> filters = List.of();
    private final JButton btnClearFilters = UiUtil.button("Bỏ lọc", null, (char) 0);
    private boolean refreshing;
    private JComponent form;
    private transient T current;                              // bản ghi đang ở trên biểu mẫu, null nếu đang nhập mới
    private boolean currentHidden;                            // dòng của bản ghi đó đang bị từ khóa hoặc ô lọc ẩn đi
    private transient List<Object> savedValues = List.of();   // nội dung biểu mẫu khi vừa mở bản ghi đó

    protected CrudPanel(String title, String... columns) {
        this.title = title;
        this.rows = new Rows(columns);
        this.table = new JTable(rows);
    }

    // ----- Lớp con bắt buộc viết -----

    /** Đọc danh sách từ DAO theo từ khóa (rỗng = tất cả). */
    protected abstract List<T> search(String keyword) throws SQLException;

    /** Giá trị các cột của một dòng, đúng thứ tự tên cột. */
    protected abstract Object[] toRow(T item);

    // ----- Nhật ký và nhận biết bản ghi: ghi đè khi màn hình có thêm, sửa, xóa -----

    /** Tên bảng ghi vào nhật ký thao tác. */
    protected String tableName() {
        throw new UnsupportedOperationException();
    }

    /** Khóa của bản ghi, để ghi nhật ký và tìm lại dòng vừa lưu trong bảng. */
    protected String recordId(T item) {
        throw new UnsupportedOperationException();
    }

    // ----- Danh sách chọn: ghi đè khi màn hình có JComboBox lấy dữ liệu từ CSDL hoặc có ô lọc -----

    /** Nạp lại các JComboBox lấy dữ liệu từ CSDL, chạy trước mỗi lần tải bảng. */
    protected void loadLists() throws SQLException {
    }

    /** Các ô lọc tạo bằng {@link UiUtil#filterCombo}. Đổi lựa chọn là bảng tự tải lại. */
    protected List<JComboBox<?>> createFilters() {
        return List.of();
    }

    /** Phần số liệu nằm ngay trên bảng, chỉ dùng cho màn hình không có biểu mẫu. */
    protected JComponent createSummary() {
        return null;
    }

    // ----- Biểu mẫu: ghi đè khi màn hình có thêm, sửa, xóa -----

    /** @return biểu mẫu nhập liệu, hoặc null nếu màn hình chỉ xem */
    protected JComponent createForm() {
        return null;
    }

    /** Đưa dữ liệu dòng đang chọn lên biểu mẫu. */
    protected void fillForm(T item) {
    }

    /** Xóa trắng biểu mẫu và bỏ đánh dấu lỗi. */
    protected void clearForm() {
    }

    /** Đọc và kiểm tra biểu mẫu. */
    protected T readForm() throws ValidationException {
        throw new UnsupportedOperationException();
    }

    /** Ném ValidationException nếu có lỗi chỉ kiểm tra được bằng cách hỏi CSDL. */
    protected void insert(T item) throws SQLException, ValidationException {
        throw new UnsupportedOperationException();
    }

    /** @return false nếu bản ghi không còn tồn tại */
    protected boolean update(T item) throws SQLException, ValidationException {
        throw new UnsupportedOperationException();
    }

    /** @return false nếu bản ghi không còn tồn tại */
    protected boolean delete(T item) throws SQLException {
        throw new UnsupportedOperationException();
    }

    /** Câu hỏi trong hộp xác nhận xóa. Có thể đọc CSDL để báo dữ liệu nào sẽ mất theo. */
    protected String deleteMessage(T item) throws SQLException {
        return "Xóa " + item + "?\nKhông thể hoàn tác.";
    }

    /**
     * Câu cảnh báo cần người dùng đồng ý trước khi lưu, null nếu không cần hỏi.
     *
     * @param before bản ghi trước khi sửa, null nếu đang thêm mới
     * @param after bản ghi đọc từ biểu mẫu
     */
    protected String saveWarning(T before, T after) throws SQLException {
        return null;
    }

    /** Nút riêng của màn hình, đặt sau các nút chung. Chỉ bật khi đang chọn một dòng. */
    protected List<JButton> createRowButtons() {
        return List.of();
    }

    /** Nút không cần chọn dòng, ví dụ nhập và xuất Excel. Đặt bên phải các ô lọc. */
    protected List<JButton> createToolButtons() {
        return List.of();
    }

    /** Người dùng hiện tại có được thêm và sửa không. */
    protected boolean canEdit() {
        return true;
    }

    /** Người dùng hiện tại có được xóa không. */
    protected boolean canDelete() {
        return true;
    }

    /** false thì ẩn hẳn nút Xóa, dùng cho màn hình không có chức năng xóa. */
    protected boolean supportsDelete() {
        return true;
    }

    // ----- Phần dùng chung -----

    protected final void initUi() {
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 10, 16));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.add(UiUtil.title(title), BorderLayout.NORTH);
        form = createForm();
        JPanel toolbar = new JPanel(new BorderLayout());
        if (form != null) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UiUtil.BORDER), BorderFactory.createEmptyBorder(8, 10, 10, 10)));
            card.add(form);
            lblHint.setForeground(UiUtil.MUTED);
            lblHint.setBorder(BorderFactory.createEmptyBorder(4, 6, 0, 0));
            card.add(lblHint, BorderLayout.SOUTH);
            top.add(card, BorderLayout.CENTER);
            toolbar.add(createButtons(), BorderLayout.WEST);
        }
        toolbar.add(createSearchBar(), BorderLayout.EAST);
        filters = createFilters();
        List<JButton> toolButtons = createToolButtons();
        if (!filters.isEmpty() || !toolButtons.isEmpty()) {
            // Không có biểu mẫu thì cũng không có nút Thêm, Sửa, Xóa, nên ô lọc nằm cùng hàng với ô tìm kiếm
            toolbar.add(createFilterBar(toolButtons), form != null ? BorderLayout.SOUTH : BorderLayout.CENTER);
        }
        if (form != null) {
            top.add(toolbar, BorderLayout.SOUTH);
        } else {
            top.add(toolbar, BorderLayout.CENTER);
            JComponent summary = createSummary();
            if (summary != null) {
                top.add(summary, BorderLayout.SOUTH);
            }
        }

        UiUtil.setupTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onSelectionChanged();
            }
        });
        lblCount.setForeground(UiUtil.MUTED);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(lblCount, BorderLayout.SOUTH);
        updateButtons();
    }

    private JPanel createButtons() {
        btnAdd = UiUtil.primaryButton("Thêm", "plus", 'T');
        btnUpdate = UiUtil.button("Sửa", "pencil", 'S');
        btnDelete = UiUtil.button("Xóa", "trash-2", 'X');
        JButton btnClear = UiUtil.button("Làm mới", "refresh-cw", 'M');
        btnAdd.addActionListener(e -> save(true));
        btnUpdate.addActionListener(e -> save(false));
        btnDelete.addActionListener(e -> deleteSelected());
        btnDelete.setVisible(supportsDelete());
        btnClear.addActionListener(e -> resetForm());

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.add(btnAdd);
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnClear);
        rowButtons = createRowButtons();
        rowButtons.forEach(panel::add);
        return panel;
    }

    private JPanel createSearchBar() {
        txtKeyword.putClientProperty("JTextField.placeholderText", "Từ khóa");
        txtKeyword.putClientProperty("JTextField.showClearButton", true);
        txtKeyword.setPreferredSize(new Dimension(txtKeyword.getPreferredSize().width, 32));
        txtKeyword.addActionListener(e -> refreshData());
        JButton btnSearch = UiUtil.button("Tìm", "search", (char) 0);
        btnSearch.addActionListener(e -> refreshData());

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.add(txtKeyword);
        panel.add(btnSearch);
        return panel;
    }

    private JPanel createFilterBar(List<JButton> toolButtons) {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        // GridLayout để các ô lọc co giãn theo độ rộng cửa sổ
        JPanel filterPanel = new JPanel(new GridLayout(1, 0, 8, 0));
        if (!filters.isEmpty()) {
            for (JComboBox<?> filter : filters) {
                filter.addActionListener(e -> refreshData());
                filterPanel.add(filter);
            }
            btnClearFilters.addActionListener(e -> clearFilters());
            buttons.add(btnClearFilters);
        }
        toolButtons.forEach(buttons::add);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(btnAdd != null ? 8 : 0, 8, 0, 0));
        panel.add(filterPanel, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.EAST);
        return panel;
    }

    private void clearFilters() {
        refreshing = true;   // chỉ tải lại một lần sau khi đã bỏ hết các ô lọc
        txtKeyword.setText("");
        filters.forEach(filter -> filter.setSelectedItem(null));
        refreshing = false;
        refreshData();
    }

    private boolean isFiltering() {
        return !txtKeyword.getText().isBlank() || filters.stream().anyMatch(f -> f.getSelectedItem() != null);
    }

    @Override
    public void refreshData() {
        if (refreshing) {
            return;   // các JComboBox tự phát sự kiện khi đang được nạp lại
        }
        boolean unsaved = hasUnsavedChanges();
        refreshing = true;
        try {
            if (SessionCheck.expired(this)) {
                return;
            }
            loadLists();
            rows.setItems(search(txtKeyword.getText()));
            if (unsaved) {
                reselectCurrent();
            } else if (current != null) {
                resetForm();   // tải lại làm mất dòng đang chọn, nên bỏ luôn dữ liệu cũ trên biểu mẫu
            }
            UiUtil.fitColumns(table);
            int count = rows.getRowCount();
            lblCount.setText(count == 0 ? "Không tìm thấy kết quả phù hợp" : "Hiển thị " + count + " dòng"
                    + (isFiltering() ? " (đang lọc)" : ""));
            btnClearFilters.setEnabled(isFiltering());
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);
        } finally {
            refreshing = false;
        }
    }

    /** Bản ghi đang chọn, null nếu chưa chọn. */
    protected final T selectedItem() {
        return current;
    }

    /** Đang sửa một bản ghi mà chưa bấm Sửa. */
    private boolean hasUnsavedChanges() {
        return current != null && canEdit() && !currentValues().equals(savedValues);
    }

    /** Nội dung biểu mẫu, để biết người dùng đã sửa gì chưa. Màn hình chỉ xem thì luôn rỗng. */
    private List<Object> currentValues() {
        return form == null ? List.of() : formValues(form);
    }

    private static List<Object> formValues(Container container) {
        List<Object> values = new ArrayList<>();
        for (Component component : container.getComponents()) {
            if (component instanceof JTextComponent field) {
                values.add(field.getText());
            } else if (component instanceof JComboBox<?> comboBox) {
                values.add(comboBox.getSelectedItem());
            } else if (component instanceof PhotoField photoField) {
                values.add(photoField.isChanged());
            } else if (component instanceof Container child) {
                values.addAll(formValues(child));
            }
        }
        return values;
    }

    /**
     * Đánh dấu lại dòng đang sửa dở sau khi tải lại bảng. Nếu dòng bị lọc ẩn đi thì vẫn giữ biểu mẫu
     * nhưng khóa các nút, để không sửa hay xóa nhầm một bản ghi không nhìn thấy.
     */
    private void reselectCurrent() {
        int index = rows.items.indexOf(current);
        if (index >= 0) {
            int row = table.convertRowIndexToView(index);
            table.setRowSelectionInterval(row, row);
        }
        currentHidden = index < 0 && isFiltering();
        updateButtons();
    }

    /** Các dòng đang hiện trong bảng, đúng thứ tự người dùng đang sắp xếp. */
    protected final List<T> visibleItems() {
        return IntStream.range(0, table.getRowCount())
                .mapToObj(row -> rows.items.get(table.convertRowIndexToModel(row))).toList();
    }

    private void onSelectionChanged() {
        if (refreshing) {
            return;   // tải lại bảng làm mất dòng đang chọn, refreshData sẽ xử lý
        }
        int row = table.getSelectedRow();
        // Bảng có thể đang được sắp xếp nên phải đổi sang chỉ số thật
        T item = row < 0 ? null : rows.items.get(table.convertRowIndexToModel(row));
        if (!Objects.equals(item, current)) {   // sắp xếp cột cũng phát sự kiện này, khi đó giữ phần đang sửa
            setCurrent(item);
        }
    }

    private void setCurrent(T item) {
        current = item;
        currentHidden = false;
        updateButtons();
        clearForm();
        if (item != null) {
            fillForm(item);
            savedValues = currentValues();
        }
    }

    private void updateButtons() {
        if (btnUpdate != null) {
            boolean usable = current != null && !currentHidden;
            // Biểu mẫu đang chứa bản ghi có sẵn thì không cho Thêm, tránh thêm trùng mã
            btnAdd.setEnabled(current == null && canEdit());
            btnUpdate.setEnabled(usable && canEdit());
            btnDelete.setEnabled(usable && canDelete());
            rowButtons.forEach(button -> button.setEnabled(usable));
            lblHint.setText(hint());
        }
    }

    private String hint() {
        if (!canEdit()) {
            return "Tài khoản này chỉ được xem.";
        }
        if (currentHidden) {
            return current + " đang sửa dở nhưng bị lọc ẩn. Bỏ lọc để sửa tiếp, hoặc bấm Làm mới.";
        }
        return current == null
                ? "Nhập thông tin rồi bấm Thêm, hoặc chọn một dòng để "
                        + (supportsDelete() && canDelete() ? "sửa, xóa." : "sửa.")
                : "Đang chọn " + current + ". Muốn thêm mới, bấm Làm mới.";
    }

    private void resetForm() {
        table.clearSelection();
        setCurrent(null);
    }

    /** Bỏ chọn và tải lại bảng, dùng sau khi một nút riêng của màn hình đã thay đổi dữ liệu. */
    protected final void reload() {
        resetForm();
        refreshData();
    }

    private void save(boolean isNew) {
        try {
            if (SessionCheck.expired(this)) {
                return;
            }
            T item = readForm();
            String warning = saveWarning(isNew ? null : current, item);
            if (warning != null && !MessageUtil.confirm(this, warning, "Lưu")) {
                return;
            }
            boolean saved = true;
            if (isNew) {
                insert(item);
            } else {
                saved = update(item);
            }
            if (saved) {
                ActivityLogger.log(isNew ? LogAction.INSERT : LogAction.UPDATE, tableName(), recordId(item));
            }
            reload();
            if (!saved) {
                MessageUtil.warning(this, "Bản ghi này không còn trong cơ sở dữ liệu.");
            } else if (isFiltering()
                    && rows.items.stream().noneMatch(row -> recordId(row).equals(recordId(item)))) {
                MessageUtil.info(this, "Đã lưu " + item + ".\nBảng đang được lọc nên không hiện dòng này.");
            }
        } catch (ValidationException e) {
            MessageUtil.validation(this, e);
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);
        }
    }

    private void deleteSelected() {
        T item = selectedItem();
        if (item == null) {
            return;
        }
        try {
            if (SessionCheck.expired(this)) {
                return;
            }
            if (!MessageUtil.confirmDelete(this, deleteMessage(item))) {
                return;
            }
            if (delete(item)) {
                ActivityLogger.log(LogAction.DELETE, tableName(), recordId(item));
            } else {
                MessageUtil.warning(this, "Bản ghi này không còn trong cơ sở dữ liệu.");
            }
            reload();
        } catch (SQLException e) {
            MessageUtil.dbError(this, e);
        }
    }

    /** Dữ liệu của JTable, giữ nguyên các đối tượng để lấy lại khi chọn dòng. */
    private final class Rows extends AbstractTableModel {

        private final String[] columns;
        private List<T> items = List.of();

        Rows(String[] columns) {
            this.columns = columns;
        }

        void setItems(List<T> items) {
            this.items = items;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return items.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        /** Nhờ kiểu dữ liệu này, bảng sắp xếp số theo giá trị và căn phải. */
        @Override
        public Class<?> getColumnClass(int column) {
            for (int row = 0; row < items.size(); row++) {
                Object value = getValueAt(row, column);
                if (value != null) {
                    return value.getClass();
                }
            }
            return Object.class;
        }

        @Override
        public Object getValueAt(int row, int column) {
            return toRow(items.get(row))[column];
        }
    }
}
