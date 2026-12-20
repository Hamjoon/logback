package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    /** 
     * Verify that the two‑argument constructor sets the initial delay
     * correctly and that subsequent calls return the subsequent delay.
     */
    @Test
    public void testInitialAndSubsequentDelay() {
        long initial = 100L;
        long subsequent = 200L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        // first call should return the initial delay
        assertEquals("First call should return the initial delay", initial, fd.nextDelay());

        // any further call should return the subsequent delay
        for (int i = 0; i < 5; i++) {
            assertEquals("Subsequent call should return the subsequent delay", subsequent, fd.nextDelay());
        }
    }

    /**
     * Verify that the one‑argument (int) constructor creates a FixedDelay where
     * both the initial and subsequent delays are equal to the supplied value.
     */
    @Test
    public void testIntConstructorSameDelay() {
        int delay = 42;
        FixedDelay fd = new FixedDelay(delay);

        // first call returns the supplied delay
        assertEquals(delay, fd.nextDelay());

        // subsequent calls also return the same delay
        for (int i = 0; i < 3; i++) {
            assertEquals(delay, fd.nextDelay());
        }
    }

    /**
     * Edge case: zero delay. The strategy should simply return 0 for every call.
     */
    @Test
    public void testZeroDelay() {
        FixedDelay fd = new FixedDelay(0L, 0L);
        for (int i = 0; i < 4; i++) {
            assertEquals("Zero delay should always be returned", 0L, fd.nextDelay());
        }
    }

    /**
     * Edge case: negative delay values. The class does not validate inputs,
     * so it should return the negative numbers unchanged.
     */
    @Test
    public void testNegativeDelay() {
        long initial = -10L;
        long subsequent = -20L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertEquals("Initial negative delay should be returned", initial, fd.nextDelay());

        // subsequent calls should return the negative subsequent delay
        for (int i = 0; i < 3; i++) {
            assertEquals("Subsequent negative delay should be returned", subsequent, fd.nextDelay());
        }
    }

    /**
     * Edge case: very large delay values (including Long.MAX_VALUE). Ensure that
     * the values are stored and returned without overflow or alteration.
     */
    @Test
    public void testLargeDelayValues() {
        long initial = Long.MAX_VALUE - 1;
        long subsequent = Long.MAX_VALUE;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertEquals("Initial large delay should be returned correctly", initial, fd.nextDelay());

        // subsequent calls must return Long.MAX_VALUE
        for (int i = 0; i < 2; i++) {
            assertEquals("Subsequent large delay should be returned correctly", subsequent, fd.nextDelay());
        }
    }

    /**
     * Verify that after the first call, the internal state always yields the
     * subsequentDelay, regardless of how many times nextDelay() is invoked.
     */
    @Test
    public void testMultipleCallsConsistency() {
        FixedDelay fd = new FixedDelay(5L, 7L);

        // first call – initial delay
        assertEquals(5L, fd.nextDelay());

        // invoke many times and assert each time we get the subsequent delay
        for (int i = 0; i < 100; i++) {
            assertEquals("All calls after the first should return the subsequent delay",
                         7L, fd.nextDelay());
        }
    }

    /**
     * Verify that the class implements DelayStrategy correctly by checking the
     * runtime type of the returned object.
     */
    @Test
    public void testImplementsDelayStrategy() {
        FixedDelay fd = new FixedDelay(1, 1);
        assertTrue("FixedDelay should be an instance of DelayStrategy", fd instanceof DelayStrategy);
    }
}
