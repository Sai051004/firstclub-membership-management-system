package com.firstclub.membership.infrastructure.bootstrap;

import com.firstclub.membership.domain.entity.Permission;
import com.firstclub.membership.domain.entity.Role;
import com.firstclub.membership.domain.entity.User;
import com.firstclub.membership.domain.enums.RoleName;
import com.firstclub.membership.infrastructure.persistence.PermissionRepository;
import com.firstclub.membership.infrastructure.persistence.RoleRepository;
import com.firstclub.membership.infrastructure.persistence.UserRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final BootstrapProperties properties;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Map<String, String> permissions = Map.of(
                "PLAN_READ", "Read membership plans",
                "PLAN_WRITE", "Manage membership plans",
                "TIER_READ", "Read membership tiers",
                "TIER_WRITE", "Manage membership tiers",
                "BENEFIT_WRITE", "Manage benefits",
                "MEMBERSHIP_WRITE", "Manage own membership",
                "METRICS_WRITE", "Update user metrics",
                "TIER_EVALUATE", "Evaluate tiers"
        );
        permissions.forEach((name, description) ->
                permissionRepository.findByName(name).orElseGet(() -> permissionRepository.save(new Permission(name, description))));

        Role userRole = roleRepository.findByName(RoleName.USER)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.USER, "Customer role")));
        Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.ADMIN, "Administrative role")));
        if (userRole.getPermissions().isEmpty()) {
            permissionRepository.findByName("PLAN_READ").ifPresent(userRole.getPermissions()::add);
            permissionRepository.findByName("TIER_READ").ifPresent(userRole.getPermissions()::add);
            permissionRepository.findByName("MEMBERSHIP_WRITE").ifPresent(userRole.getPermissions()::add);
            roleRepository.save(userRole);
        }
        if (adminRole.getPermissions().isEmpty()) {
            adminRole.getPermissions().addAll(permissionRepository.findAll());
            roleRepository.save(adminRole);
        }

        if (properties.isEnabled() && !userRepository.existsByEmailIgnoreCase(properties.getAdminEmail())) {
            User admin = User.register(
                    properties.getAdminEmail(),
                    passwordEncoder.encode(properties.getAdminPassword()),
                    "FirstClub Admin",
                    adminRole
            );
            userRepository.save(admin);
        }
    }
}
