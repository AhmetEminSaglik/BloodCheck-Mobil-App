package com.ahmeteminsaglik.ws.business.concretes.login;

import com.ahmeteminsaglik.ws.business.abstracts.login.LoginAttemptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bellek ici (in-memory) basit rate limit: ayni anahtar (kullanici adi + IP) icin
 * {@code maxAttempts} basarisiz denemeden sonra {@code blockDuration} boyunca giris engellenir.
 * Tek instance calisan demo backend icin yeterli; birden fazla instance olursa Redis vb. gerekir.
 */
@Service
public class LoginAttemptManager implements LoginAttemptService {
    private final int maxAttempts;
    private final Duration blockDuration;
    private final Clock clock;
    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    @Autowired
    public LoginAttemptManager(@Value("${app.login.max-attempts:5}") int maxAttempts,
                               @Value("${app.login.block-minutes:15}") long blockMinutes) {
        this(maxAttempts, Duration.ofMinutes(blockMinutes), Clock.systemUTC());
    }

    LoginAttemptManager(int maxAttempts, Duration blockDuration, Clock clock) {
        this.maxAttempts = maxAttempts;
        this.blockDuration = blockDuration;
        this.clock = clock;
    }

    @Override
    public boolean isBlocked(String key) {
        Attempt attempt = attempts.get(key);
        if (attempt == null) {
            return false;
        }
        if (isExpired(attempt)) {
            attempts.remove(key, attempt);
            return false;
        }
        return attempt.count() >= maxAttempts;
    }

    @Override
    public void loginFailed(String key) {
        Instant now = clock.instant();
        attempts.compute(key, (k, old) -> (old == null || isExpired(old))
                ? new Attempt(1, now)
                : new Attempt(old.count() + 1, old.firstFailure()));
    }

    @Override
    public void loginSucceeded(String key) {
        attempts.remove(key);
    }

    private boolean isExpired(Attempt attempt) {
        return attempt.firstFailure().plus(blockDuration).isBefore(clock.instant());
    }

    private record Attempt(int count, Instant firstFailure) {
    }
}
