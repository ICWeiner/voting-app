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
 * In-memory abuse protection for the auth endpoints.
 *
 * <p>Login failures are tracked in two dimensions:</p>
 * <ul>
 *   <li>per (identifier + client IP): a tight limit catching one attacker
 *       working from one address;</li>
 *   <li>per identifier alone: a looser limit that still holds when the
 *       attacker rotates source addresses (e.g. a spoofed proxy header).</li>
 * </ul>
 * <p>Registration is capped per client IP.</p>
 *
 * <p>Good enough for a small personal deployment; a multi-instance setup would
 * want a shared store instead. The maps are bounded ({@link #MAX_TRACKED_KEYS})
 * so junk identifiers cannot grow the heap without limit.</p>
 */
@Service
public class AuthRateLimiter {

    private static final int MAX_FAILED_LOGINS_PER_IP = 5;
    private static final int MAX_FAILED_LOGINS_PER_IDENTIFIER = 10;
    private static final Duration LOGIN_WINDOW = Duration.ofMinutes(15);

    private static final int MAX_REGISTRATIONS = 3;
    private static final Duration REGISTRATION_WINDOW = Duration.ofHours(1);

    /** Hard cap on tracked keys; beyond this, stale entries are swept. */
    private static final int MAX_TRACKED_KEYS = 5000;
    private static final Duration SWEEP_CUTOFF = REGISTRATION_WINDOW;

    private final Map<String, Deque<Instant>> loginFailuresByIp = new HashMap<>();
    private final Map<String, Deque<Instant>> loginFailuresByIdentifier = new HashMap<>();
    private final Map<String, Deque<Instant>> registrations = new HashMap<>();

    private Clock clock = Clock.systemUTC();

    /** Tests can nudge the clock to exercise the windows. */
    void setClock(Clock clock) {
        this.clock = clock;
    }

    /** Throws 429 if either dimension of the login failure budget is exhausted. */
    public void assertLoginAllowed(String ipKey, String identifierKey) {
        synchronized (loginFailuresByIp) {
            if (countRecent(loginFailuresByIp.get(ipKey), LOGIN_WINDOW) >= MAX_FAILED_LOGINS_PER_IP) {
                throw lockedOut();
            }
        }
        synchronized (loginFailuresByIdentifier) {
            if (countRecent(loginFailuresByIdentifier.get(identifierKey), LOGIN_WINDOW)
                    >= MAX_FAILED_LOGINS_PER_IDENTIFIER) {
                throw lockedOut();
            }
        }
    }

    public void recordLoginFailure(String ipKey, String identifierKey) {
        synchronized (loginFailuresByIp) {
            record(loginFailuresByIp, ipKey);
        }
        synchronized (loginFailuresByIdentifier) {
            record(loginFailuresByIdentifier, identifierKey);
        }
    }

    public void clearLoginFailures(String ipKey, String identifierKey) {
        synchronized (loginFailuresByIp) {
            loginFailuresByIp.remove(ipKey);
        }
        synchronized (loginFailuresByIdentifier) {
            loginFailuresByIdentifier.remove(identifierKey);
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

    /** Call only after a successful registration: failures must not consume the quota. */
    public void recordRegistration(String key) {
        synchronized (registrations) {
            record(registrations, key);
        }
    }

    private AppException lockedOut() {
        return new AppException(
                "Demasiadas tentativas falhadas. Tente novamente dentro de alguns minutos.",
                HttpStatus.TOO_MANY_REQUESTS);
    }

    private void record(Map<String, Deque<Instant>> map, String key) {
        sweepIfTooLarge(map);
        map.computeIfAbsent(key, k -> new ArrayDeque<>()).addLast(clock.instant());
    }

    private int countRecent(Deque<Instant> attempts, Duration window) {
        if (attempts == null) {
            return 0;
        }
        Instant cutoff = clock.instant().minus(window);
        attempts.removeIf(attempt -> attempt.isBefore(cutoff));
        return attempts.size();
    }

    /** Keeps memory bounded: drop entries older than the longest window. */
    private void sweepIfTooLarge(Map<String, Deque<Instant>> map) {
        if (map.size() < MAX_TRACKED_KEYS) {
            return;
        }
        Instant cutoff = clock.instant().minus(SWEEP_CUTOFF);
        map.entrySet().removeIf(entry -> {
            entry.getValue().removeIf(attempt -> attempt.isBefore(cutoff));
            return entry.getValue().isEmpty();
        });
    }
}
