package com.firstclub.membership.shared.exception;

import java.util.UUID;
import org.springframework.http.HttpStatus;

public class UserNotFoundException extends FirstClubException {

    public UserNotFoundException(UUID id) {
        super("User not found: " + id, HttpStatus.NOT_FOUND);
    }

    public UserNotFoundException(String email) {
        super("User not found: " + email, HttpStatus.NOT_FOUND);
    }
}
