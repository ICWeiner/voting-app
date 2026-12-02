package com.joker.apostas.service;

import com.joker.apostas.exception.AppException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Basic in-memory abuse protection for the auth endpoints:
 *
 * <ul>
 *   <li>Login: a key (identifier + client IP) is locked out for the window
 *       after too many failed attempts within it.</li>
 *   <li>Registration: a client IP may only register a limited number of
 *       accounts per window.</li>
 * </ul>
 *
 * Good enough for a small personal deployment; a multi-instance setup would
 * want a shared store instead.
 */
@Service
public class AuthRateLimiter {

    private static final int MAX_FAILED_LOGINS = 5;
    private static final Duration LOGIN_WINDOW = Duration.ofMinutes(15);

    private static final int MAX_REGISTRATIONS = 3;
    private static final Duration REGISTRATION_WINDOW = Duration.ofHours(1);

    private final Map<String, Deque<Instant>> failedLogins = new HashMap<>();
    private final Map<String, Deque<Instant>> registrations = new HashMap<>();

    private Clock clock = Clock.systemUTC();

    /** Tests can nudge the clock to exercise the windows. */
    void setClock(Clock clock) {
        this.clock = clock;
    }

    /** Throws 429 if the login key is currently locked out. */
    public void assertLoginAllowed(String key) {
        synchronized (failedLogins) {
            if (countRecent(failedLogins.get(key), LOGIN_WINDOW) >= MAX_FAILED_LOGINS) {
                throw new AppException(
                        "Demasiadas tentativas falhadas. Tente novamente dentro de alguns minutos.",
                        HttpStatus.TOO_MANY_REQUESTS);
            }
        }
    }

    public void recordLoginFailure(String key) {
        synchronized (failedLogins) {
            failedLogins.computeIfAbsent(key, k -> new ArrayDeque<>()).addLast(clock.instant());
        }
    }

    public void clearLoginFailures(String key) {
        synchronized (failedLogins) {
            failedLogins.remove(key);
        }
    }

    /** Throws 429 if the client IP has registered too many accounts recently. */
    public void assertRegistrationAllowed(String key) {
        synchronized (registrations) {
            if (countRecent(registrations.get(key), REGISTRATION_WINDOW) >= MAX_REGISTRATIONS) {
                throw new AppException(
                        "Demasiadas contas criadas a partir deste endereço. Tente novamente mais tarde.",
                        HttpStatus.TOO_MANY_REQUESTS);
            }
        }
    }

    public void recordRegistration(String key) {
        synchronized (registrations) {
            registrations.computeIfAbsent(key, k -> new ArrayDeque<>()).addLast(clock.instant());
        }
    }

    private int countRecent(Deque<Instant> attempts, Duration window) {
        if (attempts == null) {
            return 0;
        }
        Instant cutoff = clock.instant().minus(window);
        attempts.removeIf(attempt -> attempt.isBefore(cutoff));
        return attempts.size();
    }
}
