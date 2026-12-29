package com.studentmanager.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class TranscriptTest {

    private static final Subject JAVA = new Subject("JAVA", "Công nghệ Java", 3, 10, 30);

    private static Score score(String subjectId, int credits, String semester, String total, Integer point) {
        return new Score("SV001", "Nguyễn Văn An", "CNTT01", subjectId, subjectId, credits, semester, semester,
                null, null, null, total == null ? null : new BigDecimal(total),
                total == null ? null : Score.letterOf(new BigDecimal(total)), point);
    }

    private static Transcript transcript(Score... scores) {
        return new Transcript("SV001", "Nguyễn Văn An", LocalDate.of(2006, 3, 15),
                "CNTT01", "Công nghệ thông tin 1", "Công nghệ thông tin", List.of(scores));
    }

    @Test
    void trungBinhTheoTinChiVaBoQuaMonChuaDuDiem() {
        Transcript.Average average = Transcript.average(List.of(
                score("A", 3, "HK1", "8.5", 4), score("B", 2, "HK1", "3.0", 0), score("C", 4, "HK1", null, null)));
        assertEquals(new Transcript.Average(5, 3, new BigDecimal("2.40")), average);
        assertNull(Transcript.average(List.of(score("C", 4, "HK1", null, null))).gpa());
    }

    @Test
    void monHocLaiChiTinhLanDiemCaoNhat() {
        Transcript t = transcript(score("TRR", 2, "HK1", "3.5", 0), score("TRR", 2, "HK2", "6.5", 2),
                score("CSDL", 3, "HK1", "8.6", 4), score("CSDL", 3, "HK2", "7.0", 3));
        assertEquals(new Transcript.Average(5, 5, new BigDecimal("3.20")), t.cumulative());
        assertEquals(List.of("HK1", "HK2"), List.copyOf(t.bySemester().keySet()));
    }

    @Test
    void diemTongKetLamTronMotChuSo() {
        // 9*10% + 8*30% + 8,5*60% = 8,4; 8,45 làm tròn lên 8,5
        assertEquals(new BigDecimal("8.4"),
                JAVA.totalScore(new BigDecimal("9"), new BigDecimal("8"), new BigDecimal("8.5")));
        BigDecimal rounded = JAVA.totalScore(new BigDecimal("8.45"), new BigDecimal("8.45"), new BigDecimal("8.45"));
        assertEquals("A", Score.letterOf(rounded));
        assertNull(JAVA.totalScore(new BigDecimal("9"), null, new BigDecimal("8")));
    }

    @Test
    void ranhGioiDiemChu() {
        String[][] cases = {{"8.5", "A"}, {"8.4", "B"}, {"7.0", "B"}, {"6.9", "C"}, {"5.5", "C"},
                {"5.4", "D"}, {"4.0", "D"}, {"3.9", "F"}, {"0.0", "F"}};
        for (String[] c : cases) {
            assertEquals(c[1], Score.letterOf(new BigDecimal(c[0])), c[0]);
        }
    }
}
