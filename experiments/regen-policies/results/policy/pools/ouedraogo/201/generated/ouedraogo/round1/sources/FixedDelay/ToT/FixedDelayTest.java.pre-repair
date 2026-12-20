package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    /**
     * Verify that the first call to {@code nextDelay()} returns the
     * {@code initialDelay} supplied to the constructor and that all
     * subsequent calls return the {@code subsequentDelay}.  The subsequent
     * value must stay constant no matter how many times it is queried.
     */
    @Test
    public void nextDelay_returnsInitialThenSubsequent_andRemainsConstant() {
        long initial = 100L;
        long subsequent = 200L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        // first call → initial delay
        assertEquals("First call should return the initial delay", initial, fd.nextDelay());

        // every later call → subsequent delay
        for (int i = 0; i < 5; i++) {
            assertEquals("Subsequent call #" + (i + 1) + " should return the subsequent delay",
                    subsequent, fd.nextDelay());
        }
    }

    /**
     * The {@code int} constructor should delegate to the two‑arg constructor
     * using the same value for both arguments.  Consequently every call to
     * {@code nextDelay()} must return that value.
     */
    @Test
    public void intConstructor_behavesLikeFixedDelayWithSameValues() {
        int delay = 150;
        FixedDelay fd = new FixedDelay(delay);

        // all calls must return the same value
        assertEquals(delay, fd.nextDelay());
        assertEquals(delay, fd.nextDelay());
        assertEquals(delay, fd.nextDelay());
    }

    /**
     * Zero is a perfectly legal delay.  The implementation must return
     * zero for each call without any special‑case handling.
     */
    @Test
    public void zeroDelays_areHandledCorrectly() {
        FixedDelay fd = new FixedDelay(0L, 0L);
        for (int i = 0; i < 3; i++) {
            assertEquals("Zero delay should be returned on call " + i, 0L, fd.nextDelay());
        }
    }

    /**
     * Negative delays are not prohibited by the API.  The class should simply
     * return the values it was constructed with.
     */
    @Test
    public void negativeDelays_areReturnedUnchanged() {
        long initial = -5L;
        long subsequent = -10L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertEquals(initial, fd.nextDelay());
        // subsequent negative value must be returned for all later calls
        for (int i = 0; i < 4; i++) {
            assertEquals(subsequent, fd.nextDelay());
        }
    }

    /**
     * Very large delay values must be preserved exactly; there must be no
     * overflow or truncation when the values are stored and returned.
     */
    @Test
    public void largeValues_doNotOverflowAndArePreserved() {
        long initial = Long.MAX_VALUE;
        long subsequent = Long.MAX_VALUE - 1;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertEquals(initial, fd.nextDelay());
        for (int i = 0; i < 3; i++) {
            assertEquals(subsequent, fd.nextDelay());
        }
    }

    /**
     * Demonstrates the same behaviour using Hamcrest matchers, showing an
     * alternative assertion style.
     */
    @Test
    public void subsequentDelayRemainsConstantAfterMultipleCalls_usingHamcrest() {
        FixedDelay fd = new FixedDelay(42L, 99L);

        // first call → initial
        assertThat(fd.nextDelay(), is(42L));

        // capture the subsequent value once
        long subsequent = fd.nextDelay();
        assertThat(subsequent, is(99L));

        // all further calls must equal the captured subsequent value
        for (int i = 0; i < 10; i++) {
            assertThat(fd.nextDelay(), is(subsequent));
        }
    }
}
