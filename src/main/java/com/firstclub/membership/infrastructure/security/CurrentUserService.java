package com.firstclub.membership.infrastructure.security;

import com.firstclub.membership.domain.entity.User;
import com.firstclub.membership.infrastructure.persistence.UserRepository;
import com.firstclub.membership.shared.exception.UnauthorizedActionException;
import com.firstclub.membership.shared.exception.UserNotFoundException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedActionException("Authentication required");
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException(authentication.getName()));
    }

    public UUID currentUserId() {
        return currentUser().getId();
    }

    public boolean isAdmin() {
        return currentUser().hasRole("ADMIN");
    }

    public void assertSelfOrAdmin(UUID userId) {
        User current = currentUser();
        if (!current.getId().equals(userId) && !current.hasRole("ADMIN")) {
            throw new UnauthorizedActionException("You can only access your own membership data");
        }
    }
}
