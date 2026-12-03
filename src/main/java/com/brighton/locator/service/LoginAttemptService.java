package com.brighton.locator.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Slows down password guessing: after 5 failed logins for a username, that username is locked for 15 minutes.
 * State is kept in memory, so it resets when the application restarts.
 */
@Service
public class LoginAttemptService {

    static final int MAX_FAILURES = 5;
    static final Duration LOCK_TIME = Duration.ofMinutes(15);
    private static final int MAX_TRACKED = 10_000;

    private static final class State {
        volatile int failures;
        volatile Instant lockedUntil;
    }

    private final Map<String, State> states = new ConcurrentHashMap<>();
    private final Clock clock;

    @Autowired
    public LoginAttemptService() {
        this(Clock.systemUTC());
    }

    LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    public void failed(String username) {
        if (username == null || username.isBlank()) return;
        if (states.size() > MAX_TRACKED) states.clear(); // protects memory from random usernames
        states.compute(key(username), (k, s) -> {
            if (s == null) s = new State();
            if (s.lockedUntil != null && !s.lockedUntil.isAfter(clock.instant())) {
                s.failures = 0;           // a previous lock has expired
                s.lockedUntil = null;
            }
            s.failures++;
            if (s.failures >= MAX_FAILURES) s.lockedUntil = clock.instant().plus(LOCK_TIME);
            return s;
        });
    }

    public boolean isLocked(String username) {
        State s = states.get(key(username));
        if (s == null || s.lockedUntil == null) return false;
        if (s.lockedUntil.isAfter(clock.instant())) return true;
        states.remove(key(username));
        return false;
    }

    public void succeeded(String username) {
        states.remove(key(username));
    }

    private String key(String username) {
        return username == null ? "" : username.trim().toLowerCase();
    }
}
