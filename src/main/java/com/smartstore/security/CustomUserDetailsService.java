package com.smartstore.security;

import com.smartstore.entity.User;
import com.smartstore.exception.ResourceNotFoundException;
import com.smartstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

/**
 * ============================================================
 *  CUSTOM USER DETAILS SERVICE
 * ============================================================
 *
 *  Spring Security calls loadUserByUsername() during authentication.
 *  We implement this interface to tell Spring where to look up users.
 *
 *  Returns a UserDetails object which Spring uses to:
 *  - Verify the password
 *  - Check if account is enabled/locked/expired
 *  - Load authorities (roles/permissions)
 *
 *  @Transactional(readOnly = true) → read-only tx for performance;
 *  also needed here because User.roles is EAGER but still loaded within JPA session.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(
                    user.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority(role.name()))
                        .collect(Collectors.toList())
                )
                .accountExpired(false)
                .accountLocked(!user.isEnabled())
                .credentialsExpired(false)
                .disabled(!user.isEnabled())
                .build();
    }
}
