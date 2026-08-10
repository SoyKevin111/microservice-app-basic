package com.microservicelab.product.exception;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiError {
    private String title;
    private int status;
    private String error;
    private List<FieldError> errors;

    public ApiError(String title, int status, String error) {
        this(title, status, error, null);
    }

    @Data
    @AllArgsConstructor
    public static class FieldError {
        private String field;
        private String message;
    }
}
