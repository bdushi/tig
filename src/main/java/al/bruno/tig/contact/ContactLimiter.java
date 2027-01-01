package al.bruno.tig.contact;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Limits how many messages one address can send, against spam. */
@Component
public class ContactLimiter {
    static final int MESSAGES = 5;
    static final Duration PERIOD = Duration.ofMinutes(10);

    private final Map<String, List<Instant>> sent = new HashMap<>();
    private final Clock clock;

    public ContactLimiter() {
        this(Clock.systemUTC());
    }

    ContactLimiter(Clock clock) {
        this.clock = clock;
    }

    /** Counts a message, unless the address has reached the limit. */
    public synchronized boolean allow(String address) {
        var now = clock.instant();
        sent.values().forEach(times -> times.removeIf(time -> !time.isAfter(now.minus(PERIOD))));
        sent.values().removeIf(List::isEmpty);
        var times = sent.computeIfAbsent(address, key -> new ArrayList<>());
        return times.size() < MESSAGES && times.add(now);
    }
}
