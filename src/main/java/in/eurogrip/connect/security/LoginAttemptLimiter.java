package in.eurogrip.connect.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Ticker;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Stops password guessing: a number gets five tries, and a successful sign-in clears the count.
 * Counts are kept in memory for 15 minutes after the last counted try.
 */
@Component
public class LoginAttemptLimiter {

    static final int MAXIMUM_ATTEMPTS = 5;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private final Cache<String, Integer> attempts;

    @Autowired
    public LoginAttemptLimiter() {
        this(Ticker.systemTicker());
    }

    LoginAttemptLimiter(Ticker ticker) {
        this.attempts = Caffeine.newBuilder()
                .expireAfterWrite(WINDOW)
                .maximumSize(10_000)
                .ticker(ticker)
                .build();
    }

    /** Counts a try before the password is checked, so parallel guesses cannot slip through. */
    public boolean tryAttempt(String phone) {
        if (attempts.asMap().getOrDefault(phone, 0) >= MAXIMUM_ATTEMPTS) {
            return false;
        }
        return attempts.asMap().merge(phone, 1, Integer::sum) <= MAXIMUM_ATTEMPTS;
    }

    public void succeeded(String phone) {
        attempts.invalidate(phone);
    }
}
