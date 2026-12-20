package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import ch.qos.logback.core.util.DelayStrategy;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    /**
     * Verify that the two‑argument constructor respects the initial delay on the first call
     * and switches to the subsequent delay for all following calls.
     */
    @Test
    public void testTwoArgumentConstructor_InitialAndSubsequentDelays() {
        long initial = 123L;
        long subsequent = 456L;
        DelayStrategy ds = new FixedDelay(initial, subsequent);

        // first invocation should return the initial value
        assertThat(ds.nextDelay(), is(initial));

        // second invocation should return the subsequent value
        assertThat(ds.nextDelay(), is(subsequent));

        // subsequent invocations must keep returning the same subsequent value
        for (int i = 0; i < 5; i++) {
            assertThat(ds.nextDelay(), is(subsequent));
        }
    }

    /**
     * The single‑argument constructor should behave like the two‑argument version
     * with both parameters equal to the supplied value.
     */
    @Test
    public void testSingleArgumentConstructor_FixedDelay() {
        int fixed = 77;
        DelayStrategy ds = new FixedDelay(fixed);

        // All calls must return the same value
        for (int i = 0; i < 4; i++) {
            assertThat(ds.nextDelay(), is((long) fixed));
        }
    }

    /**
     * Zero delay is a legal value – ensure the implementation returns 0 every time.
     */
    @Test
    public void testZeroDelay() {
        DelayStrategy ds = new FixedDelay(0L, 0L);

        for (int i = 0; i < 3; i++) {
            assertThat(ds.nextDelay(), is(0L));
        }
    }

    /**
     * Negative delays are not prevented by the class; verify that they are propagated unchanged.
     */
    @Test
    public void testNegativeDelays() {
        long initial = -10L;
        long subsequent = -20L;
        DelayStrategy ds = new FixedDelay(initial, subsequent);

        // first call returns the negative initial delay
        assertThat(ds.nextDelay(), is(initial));

        // subsequent calls return the negative subsequent delay
        for (int i = 0; i < 3; i++) {
            assertThat(ds.nextDelay(), is(subsequent));
        }
    }

    /**
     * Re‑instantiating the strategy must reset the internal state.
     */
    @Test
    public void testRecreationResetsState() {
        FixedDelay fd = new FixedDelay(5L, 10L);

        // first two calls behave as expected
        assertEquals(5L, fd.nextDelay());
        assertEquals(10L, fd.nextDelay());

        // recreate with same parameters
        fd = new FixedDelay(5L, 10L);
        assertEquals(5L, fd.nextDelay()); // should be back to the initial delay
    }
}
