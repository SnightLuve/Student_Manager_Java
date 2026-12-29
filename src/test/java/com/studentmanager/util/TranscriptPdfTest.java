package com.studentmanager.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import com.studentmanager.model.Score;
import com.studentmanager.model.Transcript;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TranscriptPdfTest {

    @Test
    void phieuDiemCoDuNoiDungVaDauTiengViet(@TempDir Path folder) throws Exception {
        Score full = new Score("SV001", "Nguyễn Văn An", "CNTT01", "JAVA", "Công nghệ Java", 3, "2026-1", "Học kỳ 1",
                new BigDecimal("9.00"), new BigDecimal("8.00"), new BigDecimal("8.50"), new BigDecimal("8.4"), "B", 3);
        Score missing = new Score("SV001", "Nguyễn Văn An", "CNTT01", "TRR", "Toán rời rạc", 2, "2026-1", "Học kỳ 1",
                null, null, null, null, null, null);
        File file = folder.resolve("phieu.pdf").toFile();
        TranscriptPdf.write(file, new Transcript("SV001", "Nguyễn Văn An", LocalDate.of(2006, 3, 15), "CNTT01",
                "Công nghệ thông tin 1", "Công nghệ thông tin", List.of(full, missing)), "Quản trị viên");

        // Đọc từ mảng byte, vì PdfReader mở thẳng file sẽ giữ khóa làm không xóa được thư mục tạm
        PdfReader reader = new PdfReader(Files.readAllBytes(file.toPath()));
        try {
            assertEquals(1, reader.getNumberOfPages());
            String text = new PdfTextExtractor(reader).getTextFromPage(1);
            for (String expected : List.of("Nguyễn Văn An", "15/03/2006", "Toán rời rạc", "8,50", "3,00")) {
                assertTrue(text.contains(expected), expected + " không có trong:\n" + text);
            }
        } finally {
            reader.close();
        }
    }
}
