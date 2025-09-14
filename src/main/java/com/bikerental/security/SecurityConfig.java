package com.bikerental.security;

import com.bikerental.security.jwt.JwtAuthenticationEntryPoint;
import com.bikerental.security.jwt.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Spring Security configuration for the bike rental application.
 * Configures both web-based authentication for Thymeleaf pages and JWT authentication for API endpoints.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf
                .ignoringRequestMatchers(
                    "/api/**",
                    "/ws/**",
                    "/uploads/**"
                )
            )
            .authorizeHttpRequests(authz -> authz
                // Public endpoints
                .requestMatchers(
                    "/", "/home", "/about", "/contact", "/pricing",
                    "/auth/login", "/auth/register", "/auth/forgot-password",
                    "/css/**", "/js/**", "/images/**", "/favicon.ico",
                    "/error", "/actuator/health"
                ).permitAll()
                
                // API authentication endpoints
                .requestMatchers(
                    "/api/auth/register", "/api/auth/login", "/api/auth/verify-otp",
                    "/api/auth/forgot-password", "/api/auth/reset-password"
                ).permitAll()
                
                // Public API endpoints
                .requestMatchers(
                    "/api/bikes", "/api/bikes/{id}",
                    "/api/pricing/calculate"
                ).permitAll()
                
                // WebSocket endpoints
                .requestMatchers("/ws/**").permitAll()
                
                // Payment webhooks
                .requestMatchers("/api/payments/webhook").permitAll()
                
                // File uploads (secured in controller)
                .requestMatchers("/uploads/**").permitAll()
                
                // Admin endpoints
                .requestMatchers(
                    "/admin/**",
                    "/api/admin/**"
                ).hasRole("ADMIN")
                
                // Fleet management endpoints
                .requestMatchers(
                    "/fleet/**",
                    "/api/fleet/**"
                ).hasAnyRole("ADMIN", "FLEET")
                
                // Support endpoints
                .requestMatchers(
                    "/support/**",
                    "/api/support/**"
                ).hasAnyRole("ADMIN", "SUPPORT", "FLEET")
                
                // User dashboard and API endpoints
                .requestMatchers(
                    "/dashboard/**",
                    "/profile/**",
                    "/bookings/**",
                    "/api/bookings/**",
                    "/api/users/profile",
                    "/api/users/update-profile",
                    "/api/payments/**",
                    "/api/notifications/**",
                    "/api/rewards/**"
                ).hasAnyRole("USER", "ADMIN", "FLEET", "SUPPORT")
                
                // Bike management (admin and fleet)
                .requestMatchers(
                    "/api/bikes/{id}/update",
                    "/api/bikes/create",
                    "/api/maintenance/**"
                ).hasAnyRole("ADMIN", "FLEET")
                
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/auth/login")
                .loginProcessingUrl("/auth/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/auth/login?error=true")
                .usernameParameter("email")
                .passwordParameter("password")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/auth/logout"))
                .logoutSuccessUrl("/auth/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                .accessDeniedPage("/error/403")
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
