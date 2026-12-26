package com.cohobby.error;

import org.springframework.http.HttpStatus;

/** 401 from the auth endpoints: bad credentials or a refresh token that cannot be used. */
public class UnauthorizedException extends ApiException {

    public UnauthorizedException(String code, String detail) {
        super(HttpStatus.UNAUTHORIZED, "Unauthorized", code, detail);
    }
}
