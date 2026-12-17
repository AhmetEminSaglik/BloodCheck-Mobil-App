package com.ahmeteminsaglik.ws.business.concretes.login;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginAttemptManagerTest {
    private static final String KEY = "patient1|127.0.0.1";

    @Test
    void blocksAfterMaxFailedAttempts() {
        LoginAttemptManager manager = new LoginAttemptManager(3, Duration.ofMinutes(15), Clock.systemUTC());
        manager.loginFailed(KEY);
        manager.loginFailed(KEY);
        assertFalse(manager.isBlocked(KEY));
        manager.loginFailed(KEY);
        assertTrue(manager.isBlocked(KEY));
    }

    @Test
    void successfulLoginResetsCounter() {
        LoginAttemptManager manager = new LoginAttemptManager(2, Duration.ofMinutes(15), Clock.systemUTC());
        manager.loginFailed(KEY);
        manager.loginSucceeded(KEY);
        manager.loginFailed(KEY);
        assertFalse(manager.isBlocked(KEY));
    }

    @Test
    void blockExpiresAfterDuration() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T10:00:00Z"));
        LoginAttemptManager manager = new LoginAttemptManager(1, Duration.ofMinutes(15), clock);
        manager.loginFailed(KEY);
        assertTrue(manager.isBlocked(KEY));

        clock.advance(Duration.ofMinutes(16));
        assertFalse(manager.isBlocked(KEY));
    }

    @Test
    void keysAreIndependent() {
        LoginAttemptManager manager = new LoginAttemptManager(1, Duration.ofMinutes(15), Clock.systemUTC());
        manager.loginFailed(KEY);
        assertFalse(manager.isBlocked("patient2|127.0.0.1"));
    }

    private static final class MutableClock extends Clock {
        private Instant now;

        MutableClock(Instant start) {
            this.now = start;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
