package com.firstclub.membership.application.dto.auth;

import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UserProfileResponse(
        UUID id,
        String email,
        String fullName,
        Set<String> roles
) {
}
