package com.firstclub.membership.shared.exception;

import java.util.UUID;
import org.springframework.http.HttpStatus;

public class BenefitNotFoundException extends FirstClubException {

    public BenefitNotFoundException(UUID id) {
        super("Benefit not found: " + id, HttpStatus.NOT_FOUND);
    }
}
