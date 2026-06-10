package com.firstclub.membership.shared.exception;

import java.util.UUID;
import org.springframework.http.HttpStatus;

public class PlanNotFoundException extends FirstClubException {

    public PlanNotFoundException(UUID id) {
        super("Membership plan not found: " + id, HttpStatus.NOT_FOUND);
    }
}
