package com.studentmanager.dao;

/** Hàm nhỏ dùng chung cho các DAO. */
final class DaoUtil {

    private DaoUtil() {
    }

    /**
     * Mẫu LIKE để tìm gần đúng: "an" thành "%an%".
     * Các ký tự đặc biệt %, _ và [ được bọc trong [] để tìm đúng nghĩa đen.
     */
    static String contains(String keyword) {
        return "%" + keyword.trim().replace("[", "[[]").replace("%", "[%]").replace("_", "[_]") + "%";
    }

    /**
     * Bảng mã để so sánh từ khóa, ghép vào câu {@code CONCAT_WS(CHAR(10), cột 1, cột 2) COLLATE %s LIKE ?}.
     * CSDL dùng Vietnamese_CI_AS, bảng mã này coi "ng", "th", "tr"... là một chữ cái nên gõ "t" không ra "Trần".
     *
     * @return bảng mã bỏ qua dấu nếu từ khóa gõ không dấu ("nguyen" ra "Nguyễn"), ngược lại thì phân biệt dấu
     */
    static String collation(String keyword) {
        boolean noAccents = keyword.chars().allMatch(c -> c < 128);
        return noAccents ? "Latin1_General_100_CI_AI" : "Latin1_General_100_CI_AS";
    }
}
