package com.studentmanager.util;

import java.util.List;

/** Dữ liệu nhập không hợp lệ. Chứa mọi lỗi để báo cho người dùng một lần. */
public class ValidationException extends Exception {

    private final transient List<String> errors;

    public ValidationException(List<String> errors) {
        super(String.join("\n", errors));
        this.errors = List.copyOf(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
