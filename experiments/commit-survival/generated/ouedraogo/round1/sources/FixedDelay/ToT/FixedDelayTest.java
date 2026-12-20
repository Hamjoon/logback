package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    /**
     * Verify that the two‑argument constructor correctly stores the initial
     * delay and the subsequent delay, and that {@link FixedDelay#nextDelay()}
     * returns the initial delay on the first call and the subsequent delay on
     * every following call.
     */
    @Test
    public void testTwoArgumentConstructorAndNextDelaySequence() {
        long initial = 123L;
        long subsequent = 456L;
        DelayStrategy ds = new FixedDelay(initial, subsequent);

        // first call – should return the initial delay
        long first = ds.nextDelay();
        assertThat("first call should return the initial delay", first, is(initial));

        // second call – should return the subsequent delay
        long second = ds.nextDelay();
        assertThat("second call should return the subsequent delay", second, is(subsequent));

        // third and subsequent calls – should keep returning the subsequent delay
        for (int i = 0; i < 5; i++) {
            long later = ds.nextDelay();
            assertThat("subsequent calls must keep returning the same subsequent delay", later, is(subsequent));
        }
    }

    /**
     * Verify that the single‑argument (int) constructor delegates to the
     * two‑argument constructor and that the value is used for both the initial
     * and subsequent delays.
     */
    @Test
    public void testSingleArgumentConstructorUsesSameDelayForAllCalls() {
        int delay = 42;
        FixedDelay fd = new FixedDelay(delay);

        // The constructor should set both fields to the same value (converted to long)
        long first = fd.nextDelay();
        assertThat(first, is((long) delay));

        // All following calls must return the same value
        for (int i = 0; i < 3; i++) {
            assertThat(fd.nextDelay(), is((long) delay));
        }
    }

    /**
     * Edge case: zero delay. The class does not forbid zero, so the behavior
     * should be that every call returns 0.
     */
    @Test
    public void testZeroDelay() {
        FixedDelay fd = new FixedDelay(0L, 0L);
        for (int i = 0; i < 4; i++) {
            assertThat(fd.nextDelay(), is(0L));
        }
    }

    /**
     * Edge case: negative delays. Although unusual, the implementation stores
     * the values verbatim; the test confirms that the negative numbers are
     * returned exactly as supplied.
     */
    @Test
    public void testNegativeDelays() {
        long initial = -10L;
        long subsequent = -20L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertThat(fd.nextDelay(), is(initial));
        // Subsequent calls should always return the negative subsequent value
        for (int i = 0; i < 3; i++) {
            assertThat(fd.nextDelay(), is(subsequent));
        }
    }

    /**
     * Large values: use Long.MAX_VALUE to ensure that the class can handle the
     * full range of a signed 64‑bit integer without overflow or truncation.
     */
    @Test
    public void testMaximumLongValues() {
        FixedDelay fd = new FixedDelay(Long.MAX_VALUE, Long.MAX_VALUE);
        // first call returns the initial (which equals Long.MAX_VALUE)
        assertThat(fd.nextDelay(), is(Long.MAX_VALUE));
        // subsequent calls also return Long.MAX_VALUE
        for (int i = 0; i < 2; i++) {
            assertThat(fd.nextDelay(), is(Long.MAX_VALUE));
        }
    }

    /**
     * Verify that the internal state (the “nextDelay” field) is correctly
     * updated after each call to {@code nextDelay()}. We do this indirectly by
     * calling {@code nextDelay()} repeatedly and checking the returned values.
     */
    @Test
    public void testStateTransitionAfterMultipleCalls() {
        FixedDelay fd = new FixedDelay(5L, 7L);
        // first call – initial
        assertThat(fd.nextDelay(), is(5L));
        // second call – subsequent
        assertThat(fd.nextDelay(), is(7L));
        // third call – still subsequent (state should stay at subsequent)
        assertThat(fd.nextDelay(), is(7L));
    }
}
