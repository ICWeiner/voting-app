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
    private final UserAccessDeniedHandler userAccessDeniedHandler;
    private final CustomUserAuthenticationProvider customUserAuthenticationProvider;
    private final JwtService jwtService;
    private final UserService userService;

    public SecurityConfig(UserAuthenticationEntryPoint userAuthenticationEntryPoint,
                          UserAccessDeniedHandler userAccessDeniedHandler,
                          CustomUserAuthenticationProvider customUserAuthenticationProvider,
                          JwtService jwtService,
                          UserService userService) {
        this.userAuthenticationEntryPoint = userAuthenticationEntryPoint;
        this.userAccessDeniedHandler = userAccessDeniedHandler;
        this.customUserAuthenticationProvider = customUserAuthenticationProvider;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        JwtAuthFilter jwtAuthFilter = new JwtAuthFilter(jwtService, userService);

        http
            .exceptionHandling(exceptionHandling ->
                exceptionHandling
                    .authenticationEntryPoint(userAuthenticationEntryPoint)
                    // authenticated users without the required role get a clean 403;
                    // the default handler's sendError triggers an /error dispatch
                    // that would be re-challenged as anonymous (401)
                    .accessDeniedHandler(userAccessDeniedHandler)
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
                // container error dispatches must pass, otherwise any error page
                // re-enters the chain as anonymous and is rewritten to 401
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.POST, "/auth/**", "/public/**").permitAll()
                // contests/contestants are readable without an account
                .requestMatchers(HttpMethod.GET, "/contests/**", "/contestants/**").permitAll()
                // managing contests/contestants and publishing results is admin-only;
                // regular users can only bet
                .requestMatchers(HttpMethod.POST, "/contests/**", "/contestants/**", "/contest-contestants/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/contests/**", "/contestants/**", "/contest-contestants/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/contests/**", "/contestants/**", "/contest-contestants/**").hasRole("ADMIN")
                .requestMatchers("/vote/**").hasAnyRole("USER", "ADMIN")
                .anyRequest().authenticated()
            )
            .authenticationProvider(customUserAuthenticationProvider);

        return http.build();
    }
}
