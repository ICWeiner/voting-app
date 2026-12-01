package com.joker.apostas.service;

import com.joker.apostas.model.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", "unit-test-secret-key");
        ReflectionTestUtils.setField(jwtService, "expirationSeconds", 3600L);
        jwtService.init();
    }

    @Test
    void createdTokenContainsUsernameAndIsValid() {
        User user = User.builder().username("diogo").password("hash").role("USER").build();

        String token = jwtService.createToken("diogo");

        assertThat(jwtService.extractUsername(token)).isEqualTo("diogo");
        assertThat(jwtService.isTokenValid(token, user)).isTrue();
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwtService.createToken("diogo");
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertThat(jwtService.extractUsername(tampered)).isNull();

        UserDetails userDetails = User.builder().username("diogo").password("hash").role("USER").build();
        assertThat(jwtService.isTokenValid(tampered, userDetails)).isFalse();
    }

    @Test
    void expiredTokenIsInvalid() {
        ReflectionTestUtils.setField(jwtService, "expirationSeconds", -1L);
        jwtService.init();

        String token = jwtService.createToken("diogo");
        UserDetails userDetails = User.builder().username("diogo").password("hash").role("USER").build();

        assertThat(jwtService.isTokenValid(token, userDetails)).isFalse();
    }
}
