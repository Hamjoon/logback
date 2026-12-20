package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    /**
     * Verify that the two‑argument constructor correctly stores the initial
     * delay and the subsequent delay, and that {@link FixedDelay#nextDelay()}
     * returns the initial delay on the first call and the subsequent delay on
     * all following calls.
     */
    @Test
    public void testTwoArgumentConstructorAndNextDelaySequence() {
        long initial = 123L;
        long subsequent = 456L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        // first call should return the initial delay
        assertEquals("First call should return initial delay", initial, fd.nextDelay());

        // subsequent calls should return the subsequent delay
        for (int i = 0; i < 5; i++) {
            assertEquals("Subsequent call #" + (i + 1) + " should return subsequent delay",
                    subsequent, fd.nextDelay());
        }
    }

    /**
     * Verify that the single‑argument constructor delegates to the two‑argument
     * constructor and sets both the initial and subsequent delays to the same
     * value.
     */
    @Test
    public void testSingleArgumentConstructor() {
        int delay = 777;
        FixedDelay fd = new FixedDelay(delay);

        // first call returns the delay value
        assertEquals("First call should return the delay supplied to the int ctor", delay, fd.nextDelay());

        // all following calls return the same delay
        for (int i = 0; i < 3; i++) {
            assertEquals("Subsequent call should continue to return the same delay",
                    delay, fd.nextDelay());
        }
    }

    /**
     * Edge case: both initial and subsequent delays are zero. The strategy
     * should always return zero.
     */
    @Test
    public void testZeroDelays() {
        FixedDelay fd = new FixedDelay(0L, 0L);
        for (int i = 0; i < 4; i++) {
            assertEquals("Zero delay should be returned each time", 0L, fd.nextDelay());
        }
    }

    /**
     * Edge case: negative delays are allowed by the class (no validation). The
     * test ensures that negative values are returned exactly as supplied.
     */
    @Test
    public void testNegativeDelays() {
        long initial = -10L;
        long subsequent = -20L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertEquals("First call should return the negative initial delay", initial, fd.nextDelay());

        for (int i = 0; i < 3; i++) {
            assertEquals("Subsequent calls should return the negative subsequent delay",
                    subsequent, fd.nextDelay());
        }
    }

    /**
     * Edge case: use Long.MAX_VALUE for initial delay and a smaller subsequent
     * delay. This checks that the class can handle the largest possible long
     * value without overflow.
     */
    @Test
    public void testMaxLongInitialDelay() {
        long initial = Long.MAX_VALUE;
        long subsequent = 1L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertEquals("First call should return Long.MAX_VALUE", Long.MAX_VALUE, fd.nextDelay());

        for (int i = 0; i < 2; i++) {
            assertEquals("Subsequent calls should return the subsequent delay",
                    subsequent, fd.nextDelay());
        }
    }

    /**
     * Verify that the internal state does not change after the first call
     * beyond setting the next delay to the subsequent value. Re‑invoking
     * {@code nextDelay()} repeatedly must always yield the same subsequent
     * value.
     */
    @Test
    public void testIdempotentSubsequentDelay() {
        FixedDelay fd = new FixedDelay(5L, 8L);
        fd.nextDelay(); // consume initial delay

        long firstSubsequent = fd.nextDelay();
        for (int i = 0; i < 10; i++) {
            assertEquals("Subsequent delay should remain constant across calls",
                    firstSubsequent, fd.nextDelay());
        }
    }
}
