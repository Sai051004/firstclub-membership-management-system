package com.firstclub.membership.shared.exception;

import org.springframework.http.HttpStatus;

public class MembershipExpiredException extends FirstClubException {

    public MembershipExpiredException(String message) {
        super(message, HttpStatus.GONE);
    }
}
