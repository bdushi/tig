package al.bruno.tig.contact;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ContactLimiterTest {
    private final Clock clock = mock(Clock.class);
    private final ContactLimiter limiter = new ContactLimiter(clock);

    @Test
    void limitsEachAddressForAWhile() {
        var start = Instant.parse("2027-01-01T12:00:00Z");
        when(clock.instant()).thenReturn(start);
        for (int i = 0; i < ContactLimiter.MESSAGES; i++) {
            assertThat(limiter.allow("a")).isTrue();
        }
        assertThat(limiter.allow("a")).isFalse();
        assertThat(limiter.allow("b")).isTrue();

        when(clock.instant()).thenReturn(start.plus(ContactLimiter.PERIOD));
        assertThat(limiter.allow("a")).isTrue();
    }
}
