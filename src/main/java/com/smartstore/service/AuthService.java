package com.smartstore.service;

import com.smartstore.dto.request.LoginRequest;
import com.smartstore.dto.request.RegisterRequest;
import com.smartstore.dto.response.AuthResponse;
import com.smartstore.dto.response.UserResponse;
import com.smartstore.entity.User;
import com.smartstore.enums.Role;
import com.smartstore.event.UserRegisteredEvent;
import com.smartstore.exception.ResourceAlreadyExistsException;
import com.smartstore.mapper.UserMapper;
import com.smartstore.repository.UserRepository;
import com.smartstore.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * ============================================================
 *  AUTH SERVICE
 * ============================================================
 *
 *  Demonstrates:
 *  1. @Service             → Spring-managed singleton bean
 *  2. @Transactional       → wraps method in a DB transaction
 *  3. @RequiredArgsConstructor → Lombok-generated constructor injection
 *  4. ApplicationEventPublisher → Spring's event bus (fire-and-forget)
 *  5. AuthenticationManager.authenticate() → Spring Security login
 *  6. PasswordEncoder.encode() → BCrypt hashing
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final UserMapper userMapper;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Register a new user.
     *
     * @Transactional: if anything fails between save and event publish,
     * the DB write is rolled back. Email is sent AFTER commit (see EventListener).
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Guard: reject duplicate emails
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException(
                    "An account with email '" + request.getEmail() + "' already exists");
        }

        // Build and persist new user
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // hash!
                .phone(request.getPhone())
                .roles(Set.of(Role.ROLE_USER))
                .build();

        user = userRepository.save(user);
        log.info("New user registered: {}", user.getEmail());

        // Fire event — EmailListener will send welcome email after TX commits
        eventPublisher.publishEvent(new UserRegisteredEvent(this, user));

        // Generate JWT tokens for immediate login after registration
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String accessToken  = jwtUtil.generateAccessToken(userDetails);
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtUtil.getExpirationMs())
                .user(userMapper.toResponse(user))
                .build();
    }

    /**
     * Login — authenticate credentials and return JWT.
     *
     * authenticationManager.authenticate() internally calls:
     * 1. UserDetailsService.loadUserByUsername(email)
     * 2. PasswordEncoder.matches(raw, encoded)
     * Throws BadCredentialsException if either fails.
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // This throws BadCredentialsException if invalid — caught by GlobalExceptionHandler
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();

        String accessToken  = jwtUtil.generateAccessToken(userDetails);
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        log.info("User logged in: {}", request.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtUtil.getExpirationMs())
                .user(userMapper.toResponse(user))
                .build();
    }
}
