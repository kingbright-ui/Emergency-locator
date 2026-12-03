package com.brighton.locator.service;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Test class for the LoginAttemptService, which manages login attempts and account locking
class LoginAttemptServiceTest {

    /** A clock we can move forward by hand. */
    // Custom Clock implementation for testing purposes, allowing manual control of time
    static class TestClock extends Clock {

        // The current time, initialized to a fixed instant for testing
        Instant now = Instant.parse("2026-10-14T00:00:00Z");

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }

        // Advances the current time by a specified duration, allowing simulation of time passing in tests
        void advance(Duration d) { now = now.plus(d); }
    }

    // Test case to verify that an account is not locked before reaching the maximum number of failed login attempts
    @Test
    void notLockedBeforeLimit() {
        LoginAttemptService s = new LoginAttemptService(new TestClock());

        // Simulate failed login attempts up to one less than the maximum allowed
        for (int i = 0; i < LoginAttemptService.MAX_FAILURES - 1; i++) s.failed("admin");
        assertFalse(s.isLocked("admin"));
    }

    // Test case to verify that an account is locked after reaching the maximum number of failed login attempts
    @Test
    void lockedAfterFiveFailures() {
        LoginAttemptService s = new LoginAttemptService(new TestClock());

        // Simulate failed login attempts equal to the maximum allowed
        for (int i = 0; i < LoginAttemptService.MAX_FAILURES; i++) s.failed("admin");
        assertTrue(s.isLocked("admin"));
        assertTrue(s.isLocked("ADMIN ")); // case and spaces do not bypass the lock
        assertFalse(s.isLocked("volunteer1")); // other users are not locked
    }

    // Test case to verify that the account lock expires after 15 minutes
    @Test
    void lockExpiresAfterFifteenMinutes() {
        TestClock clock = new TestClock();
        LoginAttemptService s = new LoginAttemptService(clock);

        // Simulate failed login attempts equal to the maximum allowed
        for (int i = 0; i < LoginAttemptService.MAX_FAILURES; i++) s.failed("admin");

        // Advance the clock by 16 minutes to simulate the passage of time beyond the lock duration
        clock.advance(Duration.ofMinutes(16));
        assertFalse(s.isLocked("admin"));
    }

    // Test case to verify that a successful login resets the failed login attempt counter
    @Test
    void successfulLoginResetsCounter() {
        LoginAttemptService s = new LoginAttemptService(new TestClock());

        // Simulate failed login attempts up to one less than the maximum allowed
        for (int i = 0; i < LoginAttemptService.MAX_FAILURES - 1; i++) s.failed("admin");

        s.succeeded("admin"); // reset the counter on a successful login
        s.failed("admin"); // this should be the first failure after the reset
        assertFalse(s.isLocked("admin"));
    }
}