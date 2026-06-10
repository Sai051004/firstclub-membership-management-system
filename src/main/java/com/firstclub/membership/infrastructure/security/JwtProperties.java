package com.firstclub.membership.infrastructure.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "firstclub.jwt")
public class JwtProperties {

    private String secret;
    private String issuer;
    private long expirationMinutes;
}
