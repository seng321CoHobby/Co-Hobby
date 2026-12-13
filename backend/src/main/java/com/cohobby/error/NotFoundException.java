package com.cohobby.error;

import org.springframework.http.HttpStatus;

/** 404: the group, project, user or other resource does not exist. */
public class NotFoundException extends ApiException {

    public NotFoundException(String detail) {
        super(HttpStatus.NOT_FOUND, "Not Found", "NOT_FOUND", detail);
    }

    public NotFoundException(String title, String code, String detail) {
        super(HttpStatus.NOT_FOUND, title, code, detail);
    }
}
