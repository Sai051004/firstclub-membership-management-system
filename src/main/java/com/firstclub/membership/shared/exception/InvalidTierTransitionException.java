package com.firstclub.membership.shared.exception;

import org.springframework.http.HttpStatus;

public class InvalidTierTransitionException extends FirstClubException {

    public InvalidTierTransitionException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
