package com.cohobby.error;

import org.springframework.http.HttpStatus;

/** 409: the request conflicts with current state, e.g. ROLE_SLOT_FULL or a skipped stage. */
public class ConflictException extends ApiException {

    public ConflictException(String detail) {
        super(HttpStatus.CONFLICT, "Conflict", "CONFLICT", detail);
    }

    public ConflictException(String title, String code, String detail) {
        super(HttpStatus.CONFLICT, title, code, detail);
    }
}
