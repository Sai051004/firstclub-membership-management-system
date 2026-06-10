package com.firstclub.membership.shared.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends FirstClubException {

    public DuplicateResourceException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
