package com.firstclub.membership.application.service;

import com.firstclub.membership.application.dto.auth.AuthResponse;
import com.firstclub.membership.application.dto.auth.LoginRequest;
import com.firstclub.membership.application.dto.auth.RegisterRequest;
import com.firstclub.membership.application.mapper.UserMapper;
import com.firstclub.membership.domain.entity.Role;
import com.firstclub.membership.domain.entity.User;
import com.firstclub.membership.domain.enums.RoleName;
import com.firstclub.membership.infrastructure.persistence.RoleRepository;
import com.firstclub.membership.infrastructure.persistence.UserRepository;
import com.firstclub.membership.infrastructure.security.FirstClubUserDetailsService;
import com.firstclub.membership.infrastructure.security.JwtService;
import com.firstclub.membership.shared.exception.DuplicateResourceException;
import com.firstclub.membership.shared.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final FirstClubUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("Email is already registered");
        }
        Role userRole = roleRepository.findByName(RoleName.USER)
                .orElseThrow(() -> new IllegalStateException("USER role is not configured"));
        User user = User.register(request.email(), passwordEncoder.encode(request.password()), request.fullName(), userRole);
        userRepository.save(user);
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        return tokenResponse(user, userDetails);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new UserNotFoundException(request.email()));
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        return tokenResponse(user, userDetails);
    }

    private AuthResponse tokenResponse(User user, UserDetails userDetails) {
        return AuthResponse.builder()
                .accessToken(jwtService.generateToken(userDetails))
                .tokenType("Bearer")
                .expiresAt(jwtService.expiresAt())
                .user(userMapper.toProfile(user))
                .build();
    }
}
