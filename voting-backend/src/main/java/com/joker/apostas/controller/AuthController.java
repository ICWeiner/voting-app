package com.joker.apostas.controller;

import com.joker.apostas.dto.CredentialsDto;
import com.joker.apostas.dto.SignUpDto;
import com.joker.apostas.dto.UserDto;
import com.joker.apostas.exception.AppException;
import com.joker.apostas.service.AuthRateLimiter;
import com.joker.apostas.service.JwtService;
import com.joker.apostas.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.net.URI;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthRateLimiter rateLimiter;

    /**
     * Only enable when the app runs behind a reverse proxy that overwrites
     * X-Forwarded-For; otherwise clients could spoof their rate-limit key.
     */
    @Value("${app.auth.trust-forwarded-for:false}")
    private boolean trustForwardedFor;

    public AuthController(UserService userService, JwtService jwtService, AuthRateLimiter rateLimiter) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/login")
    public ResponseEntity<UserDto> login(@RequestBody @Valid CredentialsDto credentialsDto,
            HttpServletRequest request) {
        String ip = clientIp(request);
        String ipKey = credentialsDto.getIdentifier() + "|" + ip;
        String identifierKey = credentialsDto.getIdentifier();
        rateLimiter.assertLoginAllowed(ipKey, identifierKey);

        try {
            UserDto userDto = userService.login(credentialsDto);
            rateLimiter.clearLoginFailures(ipKey, identifierKey);
            userDto.setToken(jwtService.createToken(userDto.getUsername()));
            return ResponseEntity.ok(userDto);
        } catch (AppException e) {
            rateLimiter.recordLoginFailure(ipKey, identifierKey);
            log.info("Failed login for '{}'", credentialsDto.getIdentifier());
            throw e;
        }
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@RequestBody @Valid SignUpDto signUpDto,
            HttpServletRequest request) {
        String ip = clientIp(request);
        rateLimiter.assertRegistrationAllowed(ip);

        UserDto createdUser = userService.register(signUpDto);
        // count only successful registrations: failed attempts must not
        // lock out a whole NAT/shared IP for an hour
        rateLimiter.recordRegistration(ip);

        createdUser.setToken(jwtService.createToken(signUpDto.getUsername()));
        return ResponseEntity.created(URI.create("/users/" + createdUser.getId())).body(createdUser);
    }

    private String clientIp(HttpServletRequest request) {
        if (trustForwardedFor) {
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }
}
