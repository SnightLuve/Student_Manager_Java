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
}
