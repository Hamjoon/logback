package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    /**
     * Verify that a FixedDelay created with distinct initial and subsequent delays
     * returns the initial delay on the first call and the subsequent delay on
     * all following calls.
     */
    @Test
    public void testInitialAndSubsequentDelayBehavior() {
        long initial = 123L;
        long subsequent = 456L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        // first call should return the initial delay
        assertThat(fd.nextDelay(), is(initial));

        // subsequent calls should always return the subsequent delay
        for (int i = 0; i < 5; i++) {
            assertThat(fd.nextDelay(), is(subsequent));
        }
    }

    /**
     * Verify that the one‑argument constructor creates a FixedDelay where the
     * initial and subsequent delays are identical.
     */
    @Test
    public void testSingleDelayConstructor() {
        int delay = 77;
        FixedDelay fd = new FixedDelay(delay);

        // All calls must return the same value
        for (int i = 0; i < 3; i++) {
            assertThat(fd.nextDelay(), is((long) delay));
        }
    }

    /**
     * Edge‑case handling: zero and negative delay values should be returned
     * exactly as supplied – the class does not enforce any range checks.
     */
    @Test
    public void testZeroAndNegativeDelays() {
        FixedDelay zeroDelay = new FixedDelay(0L, 0L);
        assertThat(zeroDelay.nextDelay(), is(0L));
        assertThat(zeroDelay.nextDelay(), is(0L));

        FixedDelay negativeDelay = new FixedDelay(-10L, -5L);
        // first call returns the initial (negative) delay
        assertThat(negativeDelay.nextDelay(), is(-10L));
        // later calls return the subsequent (negative) delay
        assertThat(negativeDelay.nextDelay(), is(-5L));
        assertThat(negativeDelay.nextDelay(), is(-5L));
    }

    /**
     * Repeated calls should never change the subsequent delay after the first
     * invocation – the internal state must stay consistent.
     */
    @Test
    public void testMultipleCallsConsistency() {
        FixedDelay fd = new FixedDelay(1L, 2L);

        // Capture a sequence of delays
        long[] expected = {1L, 2L, 2L, 2L, 2L};
        for (int i = 0; i < expected.length; i++) {
            assertThat("Iteration " + i, fd.nextDelay(), is(expected[i]));
        }
    }

    /**
     * Verify behaviour with large values, including values close to Long.MAX_VALUE.
     * This ensures that there is no overflow or sign‑issue inside nextDelay().
     */
    @Test
    public void testLargeValues() {
        long nearMax = Long.MAX_VALUE - 1;
        long max = Long.MAX_VALUE;
        FixedDelay fd = new FixedDelay(nearMax, max);

        // first call returns the initial large value
        assertThat(fd.nextDelay(), is(nearMax));

        // subsequent calls return Long.MAX_VALUE each time
        for (int i = 0; i < 3; i++) {
            assertThat(fd.nextDelay(), is(max));
        }
    }

    /**
     * Ensure that the class behaves correctly when the initial delay is the same
     * as the subsequent delay but supplied via the two‑argument constructor.
     */
    @Test
    public void testEqualInitialAndSubsequentViaTwoArgConstructor() {
        long delay = 42L;
        FixedDelay fd = new FixedDelay(delay, delay);
        for (int i = 0; i < 4; i++) {
            assertThat(fd.nextDelay(), is(delay));
        }
    }
}
