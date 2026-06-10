package com.firstclub.membership.shared.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedActionException extends FirstClubException {

    public UnauthorizedActionException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
