package com.firstclub.membership.infrastructure.bootstrap;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "firstclub.bootstrap")
public class BootstrapProperties {

    private boolean enabled;
    private String adminEmail;
    private String adminPassword;
}
