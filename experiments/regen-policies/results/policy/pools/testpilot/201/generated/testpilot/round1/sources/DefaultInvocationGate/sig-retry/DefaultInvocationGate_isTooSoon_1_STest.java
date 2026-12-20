package ch.qos.logback.core.util;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link DefaultInvocationGate#isTooSoon(long)}.
 */
public class DefaultInvocationGate_isTooSoon_1_STest {

    @Test
    public void testIsTooSoon() {
        // Create a gate that allows an invocation at most once per 1000 ms
        long interval = 1000L;
        // The three‑argument constructor is the only one available; the extra
        // parameters are not used by the {@code isTooSoon} logic in this test.
        DefaultInvocationGate gate = new DefaultInvocationGate(interval, 0L, 0L);

        long firstTime = 5_000L; // arbitrary start time

        // First invocation should NOT be considered "too soon"
        assertThat(gate.isTooSoon(firstTime), is(false));

        // A second invocation 500 ms later is within the interval → too soon
        assertThat(gate.isTooSoon(firstTime + 500L), is(true));

        // Exactly at the interval boundary (1000 ms later) is NOT too soon
        assertThat(gate.isTooSoon(firstTime + 1_000L), is(false));

        // After the interval has passed again, it should be allowed
        assertThat(gate.isTooSoon(firstTime + 2_000L), is(false));
    }
}
