package com.firstclub.membership.shared.exception;

import org.springframework.http.HttpStatus;

public class SubscriptionNotFoundException extends FirstClubException {

    public SubscriptionNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
