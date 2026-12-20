package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import ch.qos.logback.core.util.DelayStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link FixedDelay}.
 * <p>
 * The tests cover both constructors and the {@link FixedDelay#nextDelay()} method.
 * They verify the correct handling of the initial delay, the subsequent delay,
 * and edge‑case values such as zero and negative delays.
 * </p>
 */
public class FixedDelayTest {

    /**
     * Verify that the constructor with distinct initial and subsequent delays
     * returns the initial delay on the first call and the subsequent delay on
     * all following calls.
     */
    @Test
    public void testInitialAndSubsequentDelaysAreRespected() {
        long initial = 100L;
        long subsequent = 200L;
        DelayStrategy ds = new FixedDelay(initial, subsequent);

        // first call should return the initial delay
        assertEquals("First call should return the initial delay", initial, ds.nextDelay());

        // second call and several more should return the subsequent delay
        for (int i = 0; i < 5; i++) {
            assertEquals("Subsequent call #" + (i + 1) + " should return the subsequent delay",
                    subsequent, ds.nextDelay());
        }
    }

    /**
     * Verify that the single‑argument constructor sets both the initial and
     * subsequent delays to the same value.
     */
    @Test
    public void testSingleArgumentConstructorUsesSameDelayForAllCalls() {
        int delay = 150;
        DelayStrategy ds = new FixedDelay(delay);

        // All calls should return the same delay value
        for (int i = 0; i < 4; i++) {
            assertEquals("All calls should return the same delay when using the int constructor",
                    delay, ds.nextDelay());
        }
    }

    /**
     * Verify behavior when both delays are zero.
     */
    @Test
    public void testZeroDelays() {
        DelayStrategy ds = new FixedDelay(0L, 0L);
        for (int i = 0; i < 3; i++) {
            assertEquals("Zero delay should be returned on every call", 0L, ds.nextDelay());
        }
    }

    /**
     * Verify that negative delay values are returned unchanged.
     * The class does not guard against negative numbers, so the strategy should
     * simply propagate them.
     */
    @Test
    public void testNegativeDelays() {
        long initial = -5L;
        long subsequent = -10L;
        DelayStrategy ds = new FixedDelay(initial, subsequent);

        assertEquals("First call should return the negative initial delay", initial, ds.nextDelay());

        // Subsequent calls should keep returning the negative subsequent delay
        for (int i = 0; i < 3; i++) {
            assertEquals("Subsequent call should return the negative subsequent delay",
                    subsequent, ds.nextDelay());
        }
    }

    /**
     * Ensure that after the first call the internal state does not change any
     * further; i.e., the subsequent delay stays constant even after many invocations.
     */
    @Test
    public void testSubsequentDelayIsImmutableAfterFirstCall() {
        long initial = 7L;
        long subsequent = 42L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        // First call consumes the initial delay
        assertEquals(initial, fd.nextDelay());

        // Capture the value after the first call
        long afterFirst = fd.nextDelay();

        // All further calls must equal the same subsequent value
        for (int i = 0; i < 10; i++) {
            assertEquals("Subsequent delay should remain constant", afterFirst, fd.nextDelay());
        }

        // Additionally, ensure that the captured subsequent value equals the expected one
        assertEquals("Captured subsequent delay must match constructor argument", subsequent, afterFirst);
    }

    /**
     * Verify that using very large long values does not cause overflow or
     * unexpected behavior.
     */
    @Test
    public void testLargeLongDelays() {
        long initial = Long.MAX_VALUE - 1;
        long subsequent = Long.MAX_VALUE;
        DelayStrategy ds = new FixedDelay(initial, subsequent);

        assertEquals("First call should return the large initial delay", initial, ds.nextDelay());

        // Subsequent calls should consistently return Long.MAX_VALUE
        for (int i = 0; i < 3; i++) {
            assertEquals("Subsequent call should return Long.MAX_VALUE", subsequent, ds.nextDelay());
        }
    }

    /**
     * Demonstrate that the class implements {@link DelayStrategy} correctly
     * by using it through the interface reference.
     */
    @Test
    public void testPolymorphicUsageViaInterface() {
        DelayStrategy strategy = new FixedDelay(3, 9);
        assertThat("Polymorphic call should return the initial delay", strategy.nextDelay(), Matchers.is(3L));
        assertThat("Polymorphic call should return the subsequent delay thereafter", strategy.nextDelay(), Matchers.is(9L));
        assertThat("Further calls continue to return the subsequent delay", strategy.nextDelay(), Matchers.is(9L));
    }
}
