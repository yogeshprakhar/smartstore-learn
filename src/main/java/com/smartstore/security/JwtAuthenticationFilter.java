package com.smartstore.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * ============================================================
 *  JWT AUTHENTICATION FILTER
 * ============================================================
 *
 *  Extends OncePerRequestFilter → guaranteed to run ONCE per HTTP request.
 *
 *  Flow per request:
 *  1. Extract "Authorization: Bearer <token>" header
 *  2. Parse JWT → get username (email)
 *  3. Load UserDetails from DB
 *  4. Validate token (signature + expiry)
 *  5. Set Authentication in SecurityContextHolder
 *     → downstream code can call SecurityContextHolder.getContext().getAuthentication()
 *
 *  This filter is registered in SecurityConfig before
 *  UsernamePasswordAuthenticationFilter.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        // No bearer token → skip JWT processing, continue filter chain
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7); // strip "Bearer "
        final String userEmail;

        try {
            userEmail = jwtUtil.extractUsername(jwt);
        } catch (Exception e) {
            log.warn("Failed to extract username from JWT: {}", e.getMessage());
            filterChain.doFilter(request, response);
            return;
        }

        // Only authenticate if not already authenticated in this request
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

            if (jwtUtil.isTokenValid(jwt, userDetails)) {
                // Create authentication token (no password needed — JWT already verified)
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,                       // credentials = null (JWT-based)
                                userDetails.getAuthorities() // roles/permissions
                        );

                // Attach request details (IP, session) to the auth token
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Set authentication in the context → marks request as authenticated
                SecurityContextHolder.getContext().setAuthentication(authToken);

                log.debug("JWT auth set for user: {}", userEmail);
            }
        }

        filterChain.doFilter(request, response);
    }
}
