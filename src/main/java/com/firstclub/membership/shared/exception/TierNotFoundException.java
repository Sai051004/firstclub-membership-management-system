package com.firstclub.membership.shared.exception;

import java.util.UUID;
import org.springframework.http.HttpStatus;

public class TierNotFoundException extends FirstClubException {

    public TierNotFoundException(UUID id) {
        super("Membership tier not found: " + id, HttpStatus.NOT_FOUND);
    }

    public TierNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
