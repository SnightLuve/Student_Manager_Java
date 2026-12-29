package com.studentmanager.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.HeaderFooter;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.studentmanager.model.Score;
import com.studentmanager.model.Transcript;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Tạo phiếu điểm khổ A4 dạng PDF: thông tin sinh viên, một bảng cho mỗi học kỳ và kết quả tích lũy. */
public final class TranscriptPdf {

    private static final String[] COLUMNS = {"STT", "Mã môn", "Tên môn học", "Tín chỉ", "Chuyên cần",
            "Giữa kỳ", "Cuối kỳ", "Tổng kết", "Điểm chữ", "Thang 4"};
    private static final float[] WIDTHS = {6, 9, 26, 6, 9, 7, 7, 8, 7, 8};
    private static final int NAME_COLUMN = 2;

    private static final Color HEADER = new Color(0xDCE8F3);
    private static final String FONT_FOLDER = "/com/formdev/flatlaf/fonts/roboto/";   // trong flatlaf-fonts-roboto

    private final Font normal;
    private final Font bold;
    private final Font title;
    private final Font small;

    private TranscriptPdf() throws IOException {
        // Các font chuẩn của PDF không có đủ dấu tiếng Việt nên phải nhúng font vào file
        BaseFont regularBase = loadFont("Roboto-Regular.ttf");
        BaseFont boldBase = loadFont("Roboto-Bold.ttf");
        normal = new Font(regularBase, 10);
        bold = new Font(boldBase, 10);
        title = new Font(boldBase, 18, Font.NORMAL, UiUtil.PRIMARY);
        small = new Font(regularBase, 8, Font.NORMAL, UiUtil.MUTED);
    }

    private static BaseFont loadFont(String name) throws IOException {
        try (InputStream in = TranscriptPdf.class.getResourceAsStream(FONT_FOLDER + name)) {
            if (in == null) {
                throw new IOException("Thiếu font " + name + " trong chương trình");
            }
            return BaseFont.createFont(name, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, in.readAllBytes(), null);
        }
    }

    /**
     * Ghi phiếu điểm. Tạo xong toàn bộ trong bộ nhớ rồi mới ghi, nên có lỗi thì không để lại file dở dang.
     *
     * @param preparedBy họ tên người lập phiếu, in ở chỗ ký tên. Null nếu sinh viên tự tải: khi đó không có
     *                   chỗ ký mà ghi rõ đây là bản tham khảo
     */
    public static void write(File file, Transcript transcript, String preparedBy) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            new TranscriptPdf().create(out, transcript, preparedBy);
        } catch (DocumentException e) {
            throw new IOException("Không tạo được phiếu điểm", e);
        }
        Files.write(file.toPath(), out.toByteArray());
    }

    private void create(ByteArrayOutputStream out, Transcript t, String preparedBy) {
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        PdfWriter.getInstance(document, out);
        document.addTitle("Phiếu điểm " + t.studentId());
        HeaderFooter footer = new HeaderFooter(new Phrase(t.studentId() + " – trang ", small), true);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setBorder(Rectangle.NO_BORDER);
        document.setFooter(footer);
        document.open();

        Paragraph heading = new Paragraph("PHIẾU ĐIỂM SINH VIÊN", title);
        heading.setAlignment(Element.ALIGN_CENTER);
        heading.setSpacingAfter(14);
        document.add(heading);
        document.add(studentInfo(t));

        Map<String, List<Score>> semesters = t.bySemester();
        semesters.forEach((name, scores) -> document.add(semesterTable(name, scores)));
        if (semesters.size() > 1) {
            document.add(cumulative(t));
        }
        Paragraph note = new Paragraph("Điểm chữ: A từ 8,5; B từ 7,0; C từ 5,5; D từ 4,0; F dưới 4,0 (không đạt). "
                + "Môn chưa đủ điểm thành phần thì chưa tính vào điểm trung bình.", small);
        note.setSpacingBefore(8);
        document.add(note);
        if (preparedBy != null) {
            document.add(signature(preparedBy));
        } else {
            document.add(new Paragraph("Sinh viên tự tải ngày " + Validator.DATE_FORMAT.format(LocalDate.now())
                    + ", chỉ để tham khảo, không thay cho phiếu điểm có xác nhận của nhà trường.", small));
        }
        document.close();
    }

    private PdfPTable studentInfo(Transcript t) {
        PdfPTable table = new PdfPTable(new float[] {15, 38, 13, 34});
        table.setWidthPercentage(100);
        table.setSpacingAfter(6);
        addInfo(table, "Mã sinh viên:", t.studentId());
        addInfo(table, "Lớp:", t.classId() + " – " + t.className());
        addInfo(table, "Họ và tên:", t.fullName());
        addInfo(table, "Khoa:", t.facultyName());
        addInfo(table, "Ngày sinh:", Validator.DATE_FORMAT.format(t.dateOfBirth()));
        addInfo(table, "", "");
        return table;
    }

    private void addInfo(PdfPTable table, String label, String value) {
        table.addCell(plainCell(label, normal, Element.ALIGN_LEFT));
        table.addCell(plainCell(value, bold, Element.ALIGN_LEFT));
    }

    private PdfPTable semesterTable(String semesterName, List<Score> scores) {
        PdfPTable table = new PdfPTable(WIDTHS);
        table.setWidthPercentage(100);
        table.setSpacingBefore(12);
        table.setKeepTogether(true);
        table.setHeaderRows(2);   // tên học kỳ và tiêu đề cột lặp lại nếu bảng sang trang mới

        PdfPCell name = plainCell(semesterName, bold, Element.ALIGN_LEFT);
        name.setColspan(COLUMNS.length);
        name.setPaddingLeft(0);
        table.addCell(name);
        for (String column : COLUMNS) {
            PdfPCell cell = cell(column, bold, Element.ALIGN_CENTER);
            cell.setBackgroundColor(HEADER);
            table.addCell(cell);
        }
        int number = 1;
        for (Score s : scores) {
            // Đúng thứ tự của COLUMNS
            Object[] values = {number++, s.subjectId(), s.subjectName(), s.credits(), s.attendanceScore(),
                    s.midtermScore(), s.finalScore(), s.totalScore(), s.letterGrade(), s.gradePoint()};
            for (int i = 0; i < values.length; i++) {
                table.addCell(cell(format(values[i]), normal, i == NAME_COLUMN ? Element.ALIGN_LEFT : Element.ALIGN_CENTER));
            }
        }
        PdfPCell summary = cell("Điểm trung bình học kỳ (thang 4): " + describe(Transcript.average(scores)),
                bold, Element.ALIGN_RIGHT);
        summary.setColspan(COLUMNS.length);
        table.addCell(summary);
        return table;
    }

    private Paragraph cumulative(Transcript t) {
        Paragraph paragraph = new Paragraph("Điểm trung bình tích lũy (thang 4): " + describe(t.cumulative()), bold);
        paragraph.setSpacingBefore(12);
        paragraph.add(new Phrase("\nMôn học lại chỉ tính lần có điểm tổng kết cao nhất.", small));
        return paragraph;
    }

    private static String describe(Transcript.Average average) {
        return average.gpa() == null ? "chưa có"
                : format(average.gpa()) + "   –   Tín chỉ đạt: " + average.passedCredits() + "/" + average.credits();
    }

    /** Chỗ ký tên, nằm nửa bên phải và không bị tách sang hai trang. */
    private PdfPTable signature(String preparedBy) {
        LocalDate today = LocalDate.now();
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(20);
        table.setKeepTogether(true);
        String[] lines = {"Ngày %02d tháng %02d năm %d".formatted(today.getDayOfMonth(), today.getMonthValue(),
                today.getYear()), "Người lập phiếu", preparedBy};
        for (int i = 0; i < lines.length; i++) {
            table.addCell(plainCell("", normal, Element.ALIGN_LEFT));
            PdfPCell cell = plainCell(lines[i], i == 0 ? normal : bold, Element.ALIGN_CENTER);
            cell.setPaddingTop(i == 2 ? 50 : 2);   // chừa chỗ để ký
            table.addCell(cell);
        }
        return table;
    }

    private static String format(Object value) {
        if (value instanceof BigDecimal number) {
            return UiUtil.formatDecimal(number);
        }
        return value == null ? "" : value.toString();
    }

    private static PdfPCell cell(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(alignment);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(4);
        cell.setPaddingBottom(6);
        cell.setBorderColor(UiUtil.MUTED);
        return cell;
    }

    private static PdfPCell plainCell(String text, Font font, int alignment) {
        PdfPCell cell = cell(text, font, alignment);
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }
}
