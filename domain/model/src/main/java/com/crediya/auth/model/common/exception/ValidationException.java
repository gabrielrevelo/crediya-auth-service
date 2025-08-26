package com.crediya.auth.model.common.exception;

import lombok.Getter;

@Getter
public class ValidationException extends RuntimeException {
    private final String field;

    public ValidationException(String message, String field) {
        super(message);
        this.field = field;
    }

}
