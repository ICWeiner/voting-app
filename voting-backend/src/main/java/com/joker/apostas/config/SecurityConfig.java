package com.joker.apostas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.joker.apostas.security.CustomUserAuthenticationProvider;
import com.joker.apostas.service.JwtService;
import com.joker.apostas.service.UserService;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final UserAuthenticationEntryPoint userAuthenticationEntryPoint;
    private final CustomUserAuthenticationProvider customUserAuthenticationProvider;
    private final JwtService jwtService;
    private final UserService userService;

    public SecurityConfig(UserAuthenticationEntryPoint userAuthenticationEntryPoint,
                          CustomUserAuthenticationProvider customUserAuthenticationProvider,
                          JwtService jwtService,
                          UserService userService) {
        this.userAuthenticationEntryPoint = userAuthenticationEntryPoint;
        this.customUserAuthenticationProvider = customUserAuthenticationProvider;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        JwtAuthFilter jwtAuthFilter = new JwtAuthFilter(jwtService, userService);

        http
            .exceptionHandling(exceptionHandling ->
                exceptionHandling.authenticationEntryPoint(userAuthenticationEntryPoint)
            )

            // Add JWT filter before the UsernamePasswordAuthenticationFilter
            .addFilterBefore(jwtAuthFilter,
                    UsernamePasswordAuthenticationFilter.class)

            // CSRF disabled for stateless REST APIs
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Define which routes are public vs secured
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/auth/**", "/public/**").permitAll()
                // contests/contestants are readable without an account;
                // creating, editing and deleting still requires authentication
                .requestMatchers(HttpMethod.GET, "/contests/**", "/contestants/**").permitAll()
                // only admins can publish the final result of a contest
                .requestMatchers(HttpMethod.PUT, "/contests/result/**").hasRole("ADMIN")
                .requestMatchers("/vote/**").hasAnyRole("USER", "ADMIN")
                .anyRequest().authenticated()
            )
            .authenticationProvider(customUserAuthenticationProvider);

        return http.build();
    }
}
