package com.cohobby.error;

import org.springframework.http.HttpStatus;

/** 403: the caller is authenticated but is not allowed to do this, e.g. not the group OWNER. */
public class ForbiddenException extends ApiException {

    public ForbiddenException(String detail) {
        super(HttpStatus.FORBIDDEN, "Forbidden", "FORBIDDEN", detail);
    }

    public ForbiddenException(String title, String code, String detail) {
        super(HttpStatus.FORBIDDEN, title, code, detail);
    }
}
