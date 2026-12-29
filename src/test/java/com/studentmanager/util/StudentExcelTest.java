package com.studentmanager.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.studentmanager.model.ClassRoom;
import com.studentmanager.model.Student;
import com.studentmanager.model.StudentStatus;
import com.studentmanager.util.StudentExcel.ImportRow;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StudentExcelTest {

    private static final List<ClassRoom> CLASSES =
            List.of(new ClassRoom("CNTT01", "Công nghệ thông tin 1", 2024, "CNTT", "Công nghệ thông tin"));
    private static final List<Student> EXISTING = List.of(new Student("SV001", "Nguyễn Văn An", "Nam",
            LocalDate.of(2006, 3, 15), "an@example.com", null, null, StudentStatus.STUDYING, "CNTT01"));

    @TempDir
    Path folder;

    private File save(Workbook workbook) throws IOException {
        File file = folder.resolve("danh-sach").toFile();
        try (OutputStream out = new FileOutputStream(file); workbook) {
            workbook.write(out);
        }
        return file;
    }

    /** Ghi các dòng theo thứ tự cột của file mẫu, null là ô trống. */
    private List<ImportRow> read(String[]... rows) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet();
        writeRow(sheet, 0, StudentExcel.COLUMNS.toArray(String[]::new));
        for (int i = 0; i < rows.length; i++) {
            writeRow(sheet, i + 1, rows[i]);
        }
        return StudentExcel.read(save(workbook), CLASSES, EXISTING);
    }

    private static void writeRow(Sheet sheet, int index, String... values) {
        Row row = sheet.createRow(index);
        for (int i = 0; i < values.length; i++) {
            if (values[i] != null) {
                row.createCell(i).setCellValue(values[i]);
            }
        }
    }

    @Test
    void readsValidRowsAndSkipsBlankOnes() throws IOException {
        List<ImportRow> rows = read(
                new String[] {"sv101", " Trần Thị Bình ", "29/02/2004", "nữ", "cntt01", "b@example.com", "0912345678", "Huế", "bảo lưu"},
                new String[] {null, " "},
                new String[] {"SV102", "Lê Cường", "01/01/2005", "Nam", "CNTT01"});
        assertEquals(2, rows.size());
        assertEquals(new Student("SV101", "Trần Thị Bình", "Nữ", LocalDate.of(2004, 2, 29), "b@example.com",
                "0912345678", "Huế", StudentStatus.PAUSED, "CNTT01"), rows.get(0).student());
        assertEquals(4, rows.get(1).line());
        assertEquals(StudentStatus.STUDYING, rows.get(1).student().status());
        assertNull(rows.get(1).student().email());
    }

    @Test
    void reportsEveryErrorOfARow() throws IOException {
        List<ImportRow> rows = read(
                new String[] {"SV001", "A", "31/02/2004", "x", "LOP9", "AN@example.com", "12", null, "nghỉ"},
                new String[] {"SV103", "B", "01/01/2005", "Nam", "CNTT01"},
                new String[] {"sv103", "C", "01/01/2005", "Nam", "CNTT01"});
        List<String> errors = rows.get(0).errors();
        assertEquals(7, errors.size(), errors.toString());
        assertNull(rows.get(0).student());
        assertTrue(rows.get(1).errors().isEmpty());
        assertEquals(List.of("Mã SV trùng với dòng 3"), rows.get(2).errors());
    }

    /** Ô ngày và ô số của Excel, cột xếp khác thứ tự, định dạng .xls cũ. */
    @Test
    void readsNativeCellTypesFromXls() throws IOException {
        Workbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet();
        writeRow(sheet, 0, "Ghi chú", "Lớp", "Giới tính", "Ngày sinh", "Số điện thoại", "Họ và tên", "Mã SV");
        writeRow(sheet, 1, "bỏ qua", "CNTT01", "Nam", null, null, "Lê Cường");
        CellStyle dateStyle = workbook.createCellStyle();
        dateStyle.setDataFormat(workbook.createDataFormat().getFormat("m/d/yy"));
        Row row = sheet.getRow(1);
        row.createCell(3).setCellValue(LocalDate.of(2005, 4, 3));
        row.getCell(3).setCellStyle(dateStyle);
        row.createCell(4).setCellValue(912345678);
        row.createCell(6).setCellValue(2024001);
        ImportRow result = StudentExcel.read(save(workbook), CLASSES, EXISTING).get(0);
        assertEquals(List.of(), result.errors());
        assertEquals("2024001", result.student().studentId());
        assertEquals("0912345678", result.student().phone());
        assertEquals(LocalDate.of(2005, 4, 3), result.student().dateOfBirth());
    }

    /** Mã sinh viên toàn chữ số ở ô kiểu số: không được thêm số 0 như số điện thoại, không bị rút gọn. */
    @Test
    void keepsNumericStudentIds() throws IOException {
        double[] ids = {123456789, 1234567890, 202100012345.0};
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet();
        writeRow(sheet, 0, StudentExcel.COLUMNS.toArray(String[]::new));
        for (int i = 0; i < ids.length; i++) {
            writeRow(sheet, i + 1, null, "Lê Cường", "01/01/2005", "Nam", "CNTT01");
            sheet.getRow(i + 1).createCell(0).setCellValue(ids[i]);
        }
        assertEquals(List.of("123456789", "1234567890", "202100012345"),
                StudentExcel.read(save(workbook), CLASSES, EXISTING).stream().map(r -> r.student().studentId()).toList());
    }

    @Test
    void rejectsUnusableFiles() throws IOException {
        assertThrows(IOException.class, this::read);   // chỉ có dòng tiêu đề
        Workbook empty = new XSSFWorkbook();
        empty.createSheet();
        File emptyFile = save(empty);
        assertTrue(assertThrows(IOException.class, () -> StudentExcel.read(emptyFile, CLASSES, EXISTING))
                .getMessage().contains("Mã SV"));
        File text = Files.writeString(folder.resolve("a.xlsx"), "không phải Excel").toFile();
        assertThrows(IOException.class, () -> StudentExcel.read(text, CLASSES, EXISTING));
    }

    @Test
    void exportedFileCanBeImported() throws IOException {
        List<Student> students = List.of(EXISTING.get(0), new Student("SV105", "Trần Thị Bình", "Nữ", LocalDate.of(2004, 2, 29),
                null, "0912345678", "=1+1", StudentStatus.GRADUATED, "CNTT01"));
        File file = folder.resolve("xuat.xlsx").toFile();
        StudentExcel.write(file, students);
        assertEquals(students, StudentExcel.read(file, CLASSES, List.of()).stream().map(ImportRow::student).toList());
    }

    @Test
    void templateCanBeFilledAndReadBack() throws IOException {
        File template = folder.resolve("mau.xlsx").toFile();
        StudentExcel.writeTemplate(template, CLASSES);
        Workbook workbook = WorkbookFactory.create(template);
        writeRow(workbook.getSheetAt(0), 1, "SV104", "D", "03/04/2005", "Khác", "CNTT01");
        List<ImportRow> rows = StudentExcel.read(save(workbook), CLASSES, EXISTING);
        assertEquals(List.of(), rows.get(0).errors());
    }
}
