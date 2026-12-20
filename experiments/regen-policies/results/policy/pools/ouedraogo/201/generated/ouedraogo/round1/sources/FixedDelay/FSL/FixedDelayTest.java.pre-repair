package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    /**
     * Verify that the constructor with two arguments returns the
     * initial delay on the first call and the subsequent delay on all
     * later calls.
     */
    @Test
    public void testNextDelayWithInitialAndSubsequent() {
        long initial = 123L;
        long subsequent = 456L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        // first invocation should return the initial delay
        assertEquals("First call should return the initial delay", initial, fd.nextDelay());

        // second invocation should return the subsequent delay
        assertEquals("Second call should return the subsequent delay", subsequent, fd.nextDelay());

        // any further invocations must keep returning the subsequent delay
        for (int i = 0; i < 5; i++) {
            assertEquals("Subsequent calls must keep returning the subsequent delay", subsequent, fd.nextDelay());
        }
    }

    /**
     * Verify that the single‑argument constructor creates a FixedDelay
     * where both the initial and subsequent delays are the same.
     */
    @Test
    public void testSingleArgumentConstructor() {
        int delay = 77;
        FixedDelay fd = new FixedDelay(delay);

        // All calls should return the same value
        for (int i = 0; i < 4; i++) {
            assertEquals("All calls must return the same delay value", delay, fd.nextDelay());
        }
    }

    /**
     * Edge case: zero delays. The strategy should simply return 0 every time.
     */
    @Test
    public void testZeroDelays() {
        FixedDelay fd = new FixedDelay(0L, 0L);
        for (int i = 0; i < 3; i++) {
            assertEquals("Zero delay should be returned", 0L, fd.nextDelay());
        }
    }

    /**
     * Edge case: negative delays. The class does not guard against negative
     * values, so they should be returned unchanged.
     */
    @Test
    public void testNegativeDelays() {
        long initial = -10L;
        long subsequent = -5L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertEquals("First call should return the negative initial delay", initial, fd.nextDelay());
        assertEquals("Second call should return the negative subsequent delay", subsequent, fd.nextDelay());

        // subsequent calls keep returning the same negative value
        for (int i = 0; i < 3; i++) {
            assertEquals("Subsequent calls must keep returning the negative subsequent delay",
                         subsequent, fd.nextDelay());
        }
    }

    /**
     * Use extreme long values to ensure no overflow or other arithmetic
     * problems occur inside the implementation.
     */
    @Test
    public void testExtremeLongValues() {
        long initial = Long.MAX_VALUE;
        long subsequent = Long.MAX_VALUE - 1;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertEquals("First call should return Long.MAX_VALUE", initial, fd.nextDelay());
        assertEquals("Second call should return Long.MAX_VALUE-1", subsequent, fd.nextDelay());

        // subsequent calls keep returning Long.MAX_VALUE-1
        for (int i = 0; i < 2; i++) {
            assertEquals("Further calls must keep returning the subsequent extreme value",
                         subsequent, fd.nextDelay());
        }
    }

    /**
     * Verify that calling {@code nextDelay()} many times does not alter the
     * stored subsequent delay.  The test uses the Hamcrest matcher for readability.
     */
    @Test
    public void testStabilityAfterManyCalls() {
        FixedDelay fd = new FixedDelay(5L, 10L);

        // Consume the initial delay
        assertThat(fd.nextDelay(), is(5L));

        // Call nextDelay many times and collect the results
        for (int i = 0; i < 100; i++) {
            assertThat("All subsequent calls must return the same value",
                       fd.nextDelay(), is(10L));
        }
    }
}
