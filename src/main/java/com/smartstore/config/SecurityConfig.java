package com.smartstore.config;

import com.smartstore.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * ============================================================
 *  SECURITY CONFIGURATION
 * ============================================================
 *
 *  @EnableWebSecurity        → activates Spring Security's web security support
 *  @EnableMethodSecurity     → enables @PreAuthorize / @PostAuthorize on methods
 *                              (e.g., @PreAuthorize("hasRole('ADMIN')"))
 *
 *  Key concepts:
 *
 *  SecurityFilterChain → the ordered chain of filters applied to each request.
 *    We configure WHICH endpoints need authentication and which are public.
 *
 *  SessionCreationPolicy.STATELESS → NO HTTP session (JWT is stateless).
 *    Server never stores session state — every request must carry the JWT.
 *
 *  AuthenticationProvider → pluggable authentication strategy.
 *    DaoAuthenticationProvider uses UserDetailsService + PasswordEncoder.
 *
 *  AuthenticationManager → the central orchestrator that delegates to providers.
 *    We expose it as a Bean so AuthService can call authenticate().
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)    // enables @PreAuthorize
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;

    // Public endpoints — no JWT required
    private static final String[] PUBLIC_URLS = {
        "/api/v1/auth/**",
        "/api/v1/products/**",       // browsing products is public
        "/api/v1/categories/**",     // browsing categories is public
        "/swagger-ui/**",
        "/v3/api-docs/**",
        "/actuator/health",
        "/actuator/info",
        "/h2-console/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF — not needed for stateless REST APIs (JWT handles auth)
            .csrf(AbstractHttpConfigurer::disable)

            // Configure URL-level authorization rules
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(PUBLIC_URLS).permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/products/**").permitAll()
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/orders/**").hasAnyRole("USER", "ADMIN")
                .anyRequest().authenticated()           // everything else needs JWT
            )

            // Stateless session — no HttpSession, no cookies
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Register our DaoAuthenticationProvider
            .authenticationProvider(authenticationProvider())

            // Insert JWT filter BEFORE Spring's default username/password filter
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

            // Allow H2 console in frames (dev only)
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    /**
     * DaoAuthenticationProvider ties together:
     * - UserDetailsService (loads user from DB)
     * - PasswordEncoder (verifies BCrypt hash)
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * AuthenticationManager — exposed as a Bean so AuthService can inject it
     * and call manager.authenticate(new UsernamePasswordAuthenticationToken(...))
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * BCrypt with strength 12 (2^12 hashing rounds).
     * NEVER store plain-text passwords. BCrypt is adaptive (slow by design).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
