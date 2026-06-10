package com.firstclub.membership.shared.exception;

import org.springframework.http.HttpStatus;

public abstract class FirstClubException extends RuntimeException {

    private final HttpStatus status;

    protected FirstClubException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
