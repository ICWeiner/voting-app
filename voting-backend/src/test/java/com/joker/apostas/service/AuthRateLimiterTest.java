package com.joker.apostas.service;

import com.joker.apostas.exception.AppException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthRateLimiterTest {

    private MutableClock clock;
    private AuthRateLimiter limiter;

    /** A clock the test can move forward to simulate time passing. */
    private static class MutableClock extends Clock {
        private Instant instant = Instant.parse("2026-12-02T12:00:00Z");

        void advance(Duration d) { instant = instant.plus(d); }

        @Override public Instant instant() { return instant; }
        @Override public Clock withZone(java.time.ZoneId zone) { return this; }
        @Override public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
    }

    @BeforeEach
    void setUp() {
        clock = new MutableClock();
        limiter = new AuthRateLimiter();
        limiter.setClock(clock);
    }

    @Test
    void loginIsAllowedUntilTheFifthFailure() {
        for (int i = 0; i < 4; i++) {
            limiter.recordLoginFailure("diogo|1.2.3.4");
            assertThatCode(() -> limiter.assertLoginAllowed("diogo|1.2.3.4"))
                    .doesNotThrowAnyException();
        }

        limiter.recordLoginFailure("diogo|1.2.3.4");
        assertThatThrownBy(() -> limiter.assertLoginAllowed("diogo|1.2.3.4"))
                .isInstanceOf(AppException.class)
                .extracting("status")
                .isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    }

    @Test
    void successfulLoginClearsTheFailureCount() {
        for (int i = 0; i < 5; i++) {
            limiter.recordLoginFailure("diogo|1.2.3.4");
        }
        assertThatThrownBy(() -> limiter.assertLoginAllowed("diogo|1.2.3.4"))
                .isInstanceOf(AppException.class);

        limiter.clearLoginFailures("diogo|1.2.3.4");
        assertThatCode(() -> limiter.assertLoginAllowed("diogo|1.2.3.4"))
                .doesNotThrowAnyException();
    }

    @Test
    void lockoutExpiresAfterTheWindow() {
        for (int i = 0; i < 5; i++) {
            limiter.recordLoginFailure("diogo|1.2.3.4");
        }
        assertThatThrownBy(() -> limiter.assertLoginAllowed("diogo|1.2.3.4"))
                .isInstanceOf(AppException.class);

        clock.advance(Duration.ofMinutes(16));
        assertThatCode(() -> limiter.assertLoginAllowed("diogo|1.2.3.4"))
                .doesNotThrowAnyException();
    }

    @Test
    void lockoutsArePerUserAndIp() {
        for (int i = 0; i < 5; i++) {
            limiter.recordLoginFailure("diogo|1.2.3.4");
        }
        // a different user or a different IP is unaffected
        assertThatCode(() -> limiter.assertLoginAllowed("daniela|1.2.3.4"))
                .doesNotThrowAnyException();
        assertThatCode(() -> limiter.assertLoginAllowed("diogo|5.6.7.8"))
                .doesNotThrowAnyException();
    }

    @Test
    void registrationIsCappedPerIp() {
        for (int i = 0; i < 3; i++) {
            limiter.recordRegistration("1.2.3.4");
        }
        assertThatThrownBy(() -> limiter.assertRegistrationAllowed("1.2.3.4"))
                .isInstanceOf(AppException.class)
                .extracting("status")
                .isEqualTo(HttpStatus.TOO_MANY_REQUESTS);

        // another IP can still register
        assertThatCode(() -> limiter.assertRegistrationAllowed("5.6.7.8"))
                .doesNotThrowAnyException();
    }

    @Test
    void registrationCapResetsAfterAnHour() {
        for (int i = 0; i < 3; i++) {
            limiter.recordRegistration("1.2.3.4");
        }
        assertThatThrownBy(() -> limiter.assertRegistrationAllowed("1.2.3.4"))
                .isInstanceOf(AppException.class);

        clock.advance(Duration.ofHours(1).plusMinutes(1));
        assertThatCode(() -> limiter.assertRegistrationAllowed("1.2.3.4"))
                .doesNotThrowAnyException();
    }
}
