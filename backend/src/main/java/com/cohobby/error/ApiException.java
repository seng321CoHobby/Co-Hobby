package com.cohobby.error;

import org.springframework.http.HttpStatus;

/**
 * Base class for failures that services report to the client. The global handler turns it into
 * a Problem body with the given status, title, machine-readable code and detail.
 */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String title;
    private final String code;

    protected ApiException(HttpStatus status, String title, String code, String detail) {
        super(detail);
        this.status = status;
        this.title = title;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }

    public String getCode() {
        return code;
    }

    public String getDetail() {
        return getMessage();
    }
}
