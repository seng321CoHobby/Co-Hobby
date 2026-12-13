package com.cohobby.error;

import org.springframework.http.HttpStatus;

/** 400: the request breaks a validation rule that annotations cannot express. */
public class BadRequestException extends ApiException {

    public BadRequestException(String detail) {
        super(HttpStatus.BAD_REQUEST, "Invalid Request", "INVALID_INPUT", detail);
    }

    public BadRequestException(String title, String code, String detail) {
        super(HttpStatus.BAD_REQUEST, title, code, detail);
    }
}
