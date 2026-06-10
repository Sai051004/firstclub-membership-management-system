package com.firstclub.membership.infrastructure.persistence;

import com.firstclub.membership.domain.entity.Role;
import com.firstclub.membership.domain.enums.RoleName;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, UUID> {

    Optional<Role> findByName(RoleName name);
}
