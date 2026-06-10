package com.firstclub.membership.application.dto.auth;

import java.time.Instant;
import lombok.Builder;

@Builder
public record AuthResponse(
        String accessToken,
        String tokenType,
        Instant expiresAt,
        UserProfileResponse user
) {
}
