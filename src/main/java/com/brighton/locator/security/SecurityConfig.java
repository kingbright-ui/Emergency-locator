package com.brighton.locator.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Content Security Policy: the pages may load scripts and styles only from this site, jsDelivr (Bootstrap,
     * Chart.js) and unpkg (Leaflet). Map tiles come from OpenStreetMap. 'unsafe-inline' is needed because some
     * pages have small inline scripts.
     */
    private static final String CSP = "default-src 'self'; "
            + "script-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://unpkg.com; "
            + "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://unpkg.com; "
            + "img-src 'self' data: https://tile.openstreetmap.org https://unpkg.com; "
            + "font-src 'self' https://cdn.jsdelivr.net; "
            + "connect-src 'self'; "
            + "frame-ancestors 'none'; form-action 'self'; base-uri 'self'";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register", "/forgot-password", "/reset-password", "/error", "/js/**", "/css/**", "/images/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/resources/**", "/api/incidents/**", "/api/alerts/**").permitAll()
                .requestMatchers("/api/dashboard/**", "/dashboard", "/alerts/**").hasAnyRole("VOLUNTEER", "ADMIN")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/resources/*/delete").hasRole("ADMIN")
                .requestMatchers("/incidents/review", "/incidents/*/verify", "/incidents/*/reject").hasAnyRole("VOLUNTEER", "ADMIN")
                .requestMatchers("/resources/**").hasAnyRole("VOLUNTEER", "ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll())
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives(CSP))
                .referrerPolicy(ref -> ref.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .permissionsPolicy(p -> p.policy("geolocation=(self), camera=(), microphone=()")));
        // CSRF protection stays ON (default); Thymeleaf forms add the token automatically.
        // Session fixation protection is ON by default (a new session id is issued at login).
        return http.build();
    }
}
