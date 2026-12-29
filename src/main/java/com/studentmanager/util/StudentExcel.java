package com.studentmanager.util;

import com.studentmanager.model.ClassRoom;
import com.studentmanager.model.Student;
import com.studentmanager.model.StudentStatus;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** Nhập và xuất danh sách sinh viên bằng file Excel. File xuất ra có cùng các cột với file để nhập. */
public final class StudentExcel {

    private static final String ID = "Mã SV";
    private static final String NAME = "Họ và tên";
    private static final String BIRTH = "Ngày sinh";
    private static final String GENDER = "Giới tính";
    private static final String CLASS = "Lớp";
    private static final String EMAIL = "Email";
    private static final String PHONE = "Số điện thoại";
    private static final String ADDRESS = "Địa chỉ";
    private static final String STATUS = "Trạng thái";

    /** Tên cột ở dòng tiêu đề. Trong file, các cột có thể xếp theo thứ tự khác. */
    public static final List<String> COLUMNS =
            List.of(ID, NAME, BIRTH, GENDER, CLASS, EMAIL, PHONE, ADDRESS, STATUS);
    private static final List<String> REQUIRED = List.of(ID, NAME, BIRTH, GENDER, CLASS);

    private static final List<String> GENDERS = List.of("Nam", "Nữ", "Khác");
    private static final int TEMPLATE_ROWS = 1000;
    private static final int MAX_WIDTH = 60;
    private static final int COLUMN_WIDTH = 20 * 256;   // POI tính bằng 1/256 độ rộng một ký tự

    private StudentExcel() {
    }

    /**
     * Một dòng đã đọc.
     *
     * @param line số dòng trong Excel, để người dùng tìm lại
     * @param values chữ trong file, theo thứ tự {@link #COLUMNS}
     * @param student null nếu dòng có lỗi
     * @param errors rỗng nếu dòng hợp lệ
     */
    public record ImportRow(int line, List<String> values, Student student, List<String> errors) {
    }

    // ----- Đọc file -----

    /**
     * Đọc và kiểm tra trang tính đầu tiên của file .xlsx hoặc .xls, chưa ghi gì vào CSDL.
     *
     * @param classes các lớp đang có
     * @param existing các sinh viên đang có, để phát hiện trùng mã và email
     * @throws IOException nếu file không dùng được, thông báo viết sẵn để hiện cho người dùng
     */
    public static List<ImportRow> read(File file, List<ClassRoom> classes, List<Student> existing) throws IOException {
        List<ImportRow> result = new ArrayList<>();
        try (Workbook workbook = open(file)) {
            Sheet sheet = workbook.getSheetAt(0);
            Row header = sheet.getRow(sheet.getFirstRowNum());
            Map<String, Integer> positions = findColumns(header);
            RowChecker checker = new RowChecker(classes, existing);
            for (Row row : sheet) {
                if (row.getRowNum() <= header.getRowNum()) {
                    continue;
                }
                List<String> values = COLUMNS.stream().map(name -> read(row, name, positions.get(name))).toList();
                if (values.stream().allMatch(String::isEmpty)) {
                    continue;
                }
                result.add(checker.check(row.getRowNum() + 1, values));
            }
        }
        if (result.isEmpty()) {
            throw new IOException("File chưa có dòng sinh viên nào.");
        }
        return result;
    }

    private static Workbook open(File file) throws IOException {
        if (!file.isFile()) {
            throw new IOException("Không tìm thấy file này.");
        }
        try {
            return WorkbookFactory.create(file, null, true);
        } catch (EncryptedDocumentException e) {
            throw new IOException("File Excel có mật khẩu, hãy bỏ mật khẩu rồi thử lại.", e);
        } catch (IOException | RuntimeException e) {   // POI ném cả hai loại khi file sai định dạng
            throw new IOException("Không đọc được file. Hãy kiểm tra đây có phải file Excel (.xlsx, .xls) không.", e);
        }
    }

    /** Vị trí của từng cột theo tên ở dòng tiêu đề. */
    private static Map<String, Integer> findColumns(Row header) throws IOException {
        Map<String, Integer> positions = new HashMap<>();
        if (header != null) {
            for (Cell cell : header) {
                String title = read(header, cell.getColumnIndex());
                COLUMNS.stream().filter(title::equalsIgnoreCase).findFirst()
                        .ifPresent(name -> positions.putIfAbsent(name, cell.getColumnIndex()));
            }
        }
        List<String> missing = REQUIRED.stream().filter(name -> !positions.containsKey(name)).toList();
        if (!missing.isEmpty()) {
            throw new IOException("Dòng tiêu đề thiếu cột: " + String.join(", ", missing)
                    + ".\nHãy dùng file mẫu để có đúng tên cột.");
        }
        return positions;
    }

    /** Nội dung ô thuộc cột name. Số điện thoại gõ vào ô kiểu số bị Excel bỏ mất số 0 ở đầu nên phải thêm lại. */
    private static String read(Row row, String name, Integer column) {
        String text = read(row, column);
        return name.equals(PHONE) && text.matches("[1-9]\\d{8}") ? "0" + text : text;
    }

    /** Nội dung một ô dưới dạng chữ. Ô trống hoặc cột không có trong file thì trả về chuỗi rỗng. */
    private static String read(Row row, Integer column) {
        Cell cell = column == null ? null : row.getCell(column);
        if (cell == null) {
            return "";
        }
        CellType type = cell.getCellType() == CellType.FORMULA ? cell.getCachedFormulaResultType() : cell.getCellType();
        if (type == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return Validator.DATE_FORMAT.format(cell.getLocalDateTimeCellValue());
        }
        DataFormatter formatter = new DataFormatter();
        formatter.setUseCachedValuesForFormulaCells(true);
        // Excel trên máy Mac có thể lưu dấu tiếng Việt tách rời, NFC ghép lại thành một ký tự
        String text = Normalizer.normalize(formatter.formatCellValue(cell).trim(), Normalizer.Form.NFC);
        // Số dài như mã sinh viên 12 chữ số bị rút gọn thành dạng 2.021E+11
        return type == CellType.NUMERIC && text.contains("E+")
                ? BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString() : text;
    }

    /** Kiểm tra từng dòng, nhớ mã và email đã gặp để báo trùng ngay trong file. */
    private static final class RowChecker {

        private final Map<String, ClassRoom> classes = new HashMap<>();
        private final Set<String> existingIds = new HashSet<>();
        private final Set<String> existingEmails = new HashSet<>();
        private final Map<String, Integer> idLines = new HashMap<>();
        private final Map<String, Integer> emailLines = new HashMap<>();

        RowChecker(List<ClassRoom> classRooms, List<Student> students) {
            classRooms.forEach(c -> classes.put(c.classId().toUpperCase(), c));
            for (Student s : students) {
                existingIds.add(s.studentId().toUpperCase());
                if (s.email() != null) {
                    existingEmails.add(s.email().toLowerCase());
                }
            }
        }

        ImportRow check(int line, List<String> values) {
            Map<String, String> cells = new HashMap<>();
            for (int i = 0; i < COLUMNS.size(); i++) {
                cells.put(COLUMNS.get(i), values.get(i));
            }
            Validator v = new Validator();
            String id = v.code(cells.get(ID), ID, Student.MAX_ID);
            checkDuplicate(v, ID, id, line, existingIds, idLines);
            String name = v.personName(cells.get(NAME), NAME, Student.MAX_NAME);
            LocalDate birth = v.birthDate(cells.get(BIRTH), BIRTH);
            String gender = GENDERS.stream().filter(cells.get(GENDER)::equalsIgnoreCase).findFirst()
                    .orElseGet(() -> v.fail(GENDER + " phải là Nam, Nữ hoặc Khác"));
            ClassRoom classRoom = classes.get(cells.get(CLASS).toUpperCase());
            if (classRoom == null) {
                v.fail(cells.get(CLASS).isEmpty() ? CLASS + " không được để trống"
                        : "Không có lớp với mã " + cells.get(CLASS));
            }
            String email = v.email(cells.get(EMAIL), EMAIL, false);
            checkDuplicate(v, EMAIL, email == null ? null : email.toLowerCase(), line, existingEmails, emailLines);
            String phone = v.phone(cells.get(PHONE), PHONE, false);
            String address = v.text(cells.get(ADDRESS), ADDRESS, false, Student.MAX_ADDRESS);
            StudentStatus status = status(v, cells.get(STATUS));

            List<String> errors = v.getErrors();
            Student student = !errors.isEmpty() ? null
                    : new Student(id, name, gender, birth, email, phone, address, status, classRoom.classId());
            return new ImportRow(line, values, student, errors);
        }

        private static void checkDuplicate(Validator v, String label, String value, int line,
                                           Set<String> existing, Map<String, Integer> lines) {
            if (value == null) {
                return;
            }
            Integer firstLine = lines.putIfAbsent(value, line);
            if (existing.contains(value)) {
                v.fail(label + " đã có trong cơ sở dữ liệu");
            } else if (firstLine != null) {
                v.fail(label + " trùng với dòng " + firstLine);
            }
        }

        /** Để trống thì coi như đang học. */
        private static StudentStatus status(Validator v, String text) {
            if (text.isEmpty()) {
                return StudentStatus.STUDYING;
            }
            for (StudentStatus status : StudentStatus.values()) {
                if (status.toString().equalsIgnoreCase(text)) {
                    return status;
                }
            }
            return v.fail(STATUS + " phải là một trong: " + String.join(", ", statusLabels()));
        }
    }

    private static String[] statusLabels() {
        return List.of(StudentStatus.values()).stream().map(StudentStatus::toString).toArray(String[]::new);
    }

    // ----- Xuất danh sách -----

    /** Ghi danh sách ra file .xlsx, giữ nguyên thứ tự. */
    public static void write(File file, List<Student> students) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Sinh viên");
            CellStyle headerStyle = headerStyle(workbook);
            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.setDataFormat(workbook.createDataFormat().getFormat("dd/mm/yyyy"));

            int[] widths = COLUMNS.stream().mapToInt(String::length).toArray();
            Row header = sheet.createRow(0);
            for (int i = 0; i < COLUMNS.size(); i++) {
                addCell(header, i, COLUMNS.get(i), headerStyle);
            }
            for (Student s : students) {
                Row row = sheet.createRow(sheet.getLastRowNum() + 1);
                // Đúng thứ tự của COLUMNS
                Object[] values = {s.studentId(), s.fullName(), s.dateOfBirth(), s.gender(), s.classId(),
                        s.email(), s.phone(), s.address(), s.status()};
                for (int i = 0; i < values.length; i++) {
                    if (values[i] instanceof LocalDate date) {   // ngày thật của Excel, để lọc và sắp xếp được
                        Cell cell = row.createCell(i);
                        cell.setCellValue(date);
                        cell.setCellStyle(dateStyle);
                    } else if (values[i] != null) {
                        addCell(row, i, values[i].toString(), null);
                    }
                    widths[i] = Math.max(widths[i], String.valueOf(values[i]).length());
                }
            }
            for (int i = 0; i < widths.length; i++) {
                sheet.setColumnWidth(i, (Math.min(widths[i], MAX_WIDTH) + 4) * 256);
            }
            sheet.createFreezePane(0, 1);
            sheet.setAutoFilter(new CellRangeAddress(0, students.size(), 0, COLUMNS.size() - 1));
            save(workbook, file);
        }
    }

    private static void save(Workbook workbook, File file) throws IOException {
        try (OutputStream out = new FileOutputStream(file)) {
            workbook.write(out);
        }
    }

    // ----- File mẫu -----

    /** Tạo file mẫu: trang đầu để nhập, trang sau giải thích các cột và liệt kê mã lớp. */
    public static void writeTemplate(File file, List<ClassRoom> classes) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet data = workbook.createSheet("Sinh viên");
            Sheet guide = workbook.createSheet("Hướng dẫn");
            CellStyle headerStyle = headerStyle(workbook);
            CellStyle textStyle = workbook.createCellStyle();
            textStyle.setDataFormat(workbook.createDataFormat().getFormat("@"));   // giữ số 0 đầu và ngày như đã gõ

            Row header = data.createRow(0);
            for (int i = 0; i < COLUMNS.size(); i++) {
                addCell(header, i, COLUMNS.get(i), headerStyle);
                data.setColumnWidth(i, COLUMN_WIDTH);
                data.setDefaultColumnStyle(i, textStyle);
            }
            data.createFreezePane(0, 1);
            writeGuide(guide, headerStyle, classes);

            DataValidationHelper helper = data.getDataValidationHelper();
            addChoices(data, GENDER, helper.createExplicitListConstraint(GENDERS.toArray(String[]::new)));
            addChoices(data, STATUS, helper.createExplicitListConstraint(statusLabels()));
            if (!classes.isEmpty()) {
                addChoices(data, CLASS, helper.createFormulaListConstraint("'Hướng dẫn'!$D$2:$D$" + (classes.size() + 1)));
            }
            save(workbook, file);
        }
    }

    private static void writeGuide(Sheet guide, CellStyle headerStyle, List<ClassRoom> classes) {
        String[][] rows = {
            {"Cột", "Cách nhập"},
            {ID, "Bắt buộc, không trùng, tối đa " + Student.MAX_ID + " ký tự. Ví dụ: SV011"},
            {NAME, "Bắt buộc"},
            {BIRTH, "Bắt buộc, dạng dd/MM/yyyy. Ví dụ: 15/03/2006"},
            {GENDER, "Bắt buộc: " + String.join(", ", GENDERS)},
            {CLASS, "Bắt buộc, là mã lớp trong danh sách bên cạnh"},
            {EMAIL, "Không bắt buộc, không trùng"},
            {PHONE, "Không bắt buộc, 10 chữ số bắt đầu bằng 0"},
            {ADDRESS, "Không bắt buộc"},
            {STATUS, "Để trống là Đang học. Các giá trị: " + String.join(", ", statusLabels())},
        };
        for (int i = 0; i < Math.max(rows.length, classes.size() + 1); i++) {
            Row row = guide.createRow(i);
            CellStyle style = i == 0 ? headerStyle : null;
            if (i < rows.length) {
                addCell(row, 0, rows[i][0], style);
                addCell(row, 1, rows[i][1], style);
            }
            if (i <= classes.size()) {
                addCell(row, 3, i == 0 ? "Mã lớp" : classes.get(i - 1).classId(), style);
                addCell(row, 4, i == 0 ? "Tên lớp" : classes.get(i - 1).className(), style);
            }
        }
        guide.setColumnWidth(0, COLUMN_WIDTH);
        guide.setColumnWidth(1, 4 * COLUMN_WIDTH);
        guide.setColumnWidth(3, COLUMN_WIDTH);
        guide.setColumnWidth(4, 2 * COLUMN_WIDTH);
    }

    /** Danh sách thả xuống cho một cột của trang nhập liệu. */
    private static void addChoices(Sheet sheet, String column, DataValidationConstraint choices) {
        int index = COLUMNS.indexOf(column);
        sheet.addValidationData(sheet.getDataValidationHelper().createValidation(choices,
                new CellRangeAddressList(1, TEMPLATE_ROWS, index, index)));
    }

    private static CellStyle headerStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private static void addCell(Row row, int column, String text, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(text);
        cell.setCellStyle(style);
    }
}
