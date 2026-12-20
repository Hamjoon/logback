package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_setCheckIncrement_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering references remain
        policy = null;
    }

    /**
     * Supplies the {@link Duration} instances used by the parameterized test above.
     */
//     static Stream<Duration> provideSingleDurations() {
//         return // null case
//         // null case
//         Stream.// zero duration
//         of(// typical positive duration
//         null, // minute‑based duration
//         Duration.ZERO, // very large hour value
//         Duration.ofSeconds(5), // one year
//         Duration.ofMinutes(30), // millisecond precision
//         Duration.ofHours(1000), // nanosecond precision
//         Duration.ofDays(365), // negative duration
//         Duration.ofMillis(123_456_789L), Duration.ofNanos(1), Duration.ofSeconds(-10));
//     }

    @Test
    void setCheckIncrement_assignsProvidedDuration() {
        // given – a 5‑second duration (logback's Duration stores milliseconds by default)
        Duration duration = new Duration(5_000L);
        // when
        policy.setCheckIncrement(duration);
        // then
        assertSame(duration, policy.getCheckIncrement(), "The Duration set via setCheckIncrement should be returned by getCheckIncrement");
    }

    @Test
    void setCheckIncrement_allowsNullValue() {
        // given
        Duration nullDuration = null;
        // when
        policy.setCheckIncrement(nullDuration);
        // then
        assertNull(policy.getCheckIncrement(), "When null is passed to setCheckIncrement, getCheckIncrement should return null");
    }

    /**
     * Confirms that a second call to {@code setCheckIncrement} overwrites the
     * previous value.  The test sets two different durations sequentially and
     * asserts that the getter reflects the most recent call.
     */
    @Test
    void setCheckIncrement_override_lastValueWins() {
        // given
        // 5 seconds
        Duration first = new Duration(5_000L);
        // 10 seconds
        Duration second = new Duration(10_000L);
        // when
        policy.setCheckIncrement(first);
        policy.setCheckIncrement(second);
        // then
        assertSame(second, policy.getCheckIncrement(), "The last call to setCheckIncrement should overwrite the previous value");
    }

    /**
     * Repeatedly sets three distinct durations and verifies that the final value
     * stored is the last one supplied.
     */
    @Test
    void setCheckIncrement_multipleDistinctCalls_lastValueRetained() {
        // given
        Duration[] increments = new Duration[] { // 250 ms
        new Duration(250L), // 500 ms
        new Duration(500L), // 750 ms
        new Duration(750L) };
        // when
        for (Duration d : increments) {
            policy.setCheckIncrement(d);
        }
        // then
        assertSame(increments[increments.length - 1], policy.getCheckIncrement(), "After multiple distinct calls, the getter should return the last duration set");
    }
}