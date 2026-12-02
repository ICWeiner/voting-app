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
    void loginIsAllowedUntilTheFifthFailurePerIp() {
        String ipKey = "diogo|1.2.3.4";
        String identKey = "diogo";
        for (int i = 0; i < 4; i++) {
            limiter.recordLoginFailure(ipKey, identKey);
            assertThatCode(() -> limiter.assertLoginAllowed(ipKey, identKey))
                    .doesNotThrowAnyException();
        }

        limiter.recordLoginFailure(ipKey, identKey);
        assertThatThrownBy(() -> limiter.assertLoginAllowed(ipKey, identKey))
                .isInstanceOf(AppException.class)
                .extracting("status")
                .isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    }

    @Test
    void rotatingTheIpDoesNotDefeatTheIdentifierLimit() {
        // the per-identifier budget is the defense against IP/key rotation
        // (e.g. a spoofed proxy header): 10 failures lock the identifier out
        // even though every attempt comes from a different "IP"
        for (int i = 0; i < 10; i++) {
            limiter.recordLoginFailure("diogo|" + i + ".2.3.4", "diogo");
        }

        assertThatThrownBy(() -> limiter.assertLoginAllowed("diogo|11.2.3.4", "diogo"))
                .isInstanceOf(AppException.class)
                .extracting("status")
                .isEqualTo(HttpStatus.TOO_MANY_REQUESTS);

        // a different identifier from a fresh IP is unaffected
        assertThatCode(() -> limiter.assertLoginAllowed("daniela|11.2.3.4", "daniela"))
                .doesNotThrowAnyException();
    }

    @Test
    void successfulLoginClearsBothCounters() {
        String ipKey = "diogo|1.2.3.4";
        String identKey = "diogo";
        for (int i = 0; i < 5; i++) {
            limiter.recordLoginFailure(ipKey, identKey);
        }
        assertThatThrownBy(() -> limiter.assertLoginAllowed(ipKey, identKey))
                .isInstanceOf(AppException.class);

        limiter.clearLoginFailures(ipKey, identKey);
        assertThatCode(() -> limiter.assertLoginAllowed(ipKey, identKey))
                .doesNotThrowAnyException();
    }

    @Test
    void lockoutExpiresAfterTheWindow() {
        String ipKey = "diogo|1.2.3.4";
        String identKey = "diogo";
        for (int i = 0; i < 5; i++) {
            limiter.recordLoginFailure(ipKey, identKey);
        }
        assertThatThrownBy(() -> limiter.assertLoginAllowed(ipKey, identKey))
                .isInstanceOf(AppException.class);

        clock.advance(Duration.ofMinutes(16));
        assertThatCode(() -> limiter.assertLoginAllowed(ipKey, identKey))
                .doesNotThrowAnyException();
    }

    @Test
    void lockoutsArePerIdentifierAndIp() {
        String ipKey = "diogo|1.2.3.4";
        String identKey = "diogo";
        for (int i = 0; i < 5; i++) {
            limiter.recordLoginFailure(ipKey, identKey);
        }
        // a different user from the same IP is below the identifier limit
        assertThatCode(() -> limiter.assertLoginAllowed("daniela|1.2.3.4", "daniela"))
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
