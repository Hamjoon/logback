package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    /**
     * Verify that the two‑argument constructor stores the initial delay for the
     * first call and the subsequent delay for all following calls.
     */
    @Test
    public void testConstructorWithInitialAndSubsequentDelay() {
        long initial = 10L;
        long subsequent = 20L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        // first invocation returns the initial value
        assertEquals(initial, fd.nextDelay());

        // every later invocation returns the subsequent value
        assertEquals(subsequent, fd.nextDelay());
        assertEquals(subsequent, fd.nextDelay());
        assertEquals(subsequent, fd.nextDelay());
    }

    /**
     * The int‑based constructor should delegate to the long‑based one, using
     * the same value for both initial and subsequent delays.
     */
    @Test
    public void testIntConstructorDelegatesToLongConstructor() {
        int delay = 15;
        FixedDelay fd = new FixedDelay(delay);

        // first, second and third calls all return the same delay
        assertEquals((long) delay, fd.nextDelay());
        assertEquals((long) delay, fd.nextDelay());
        assertEquals((long) delay, fd.nextDelay());
    }

    /**
     * Edge cases: zero and negative delays are legal values because the class
     * does not perform validation. The behaviour should still follow the
     * contract of “initial then subsequent”.
     */
    @Test
    public void testZeroAndNegativeDelays() {
        FixedDelay zeroDelay = new FixedDelay(0L, 0L);
        assertEquals(0L, zeroDelay.nextDelay());
        assertEquals(0L, zeroDelay.nextDelay());

        FixedDelay negativeDelay = new FixedDelay(-5L, -10L);
        assertEquals(-5L, negativeDelay.nextDelay());
        assertEquals(-10L, negativeDelay.nextDelay());
        assertEquals(-10L, negativeDelay.nextDelay());
    }

    /**
     * Verify that extremely large (or small) long values are handled without
     * overflow or other side effects.
     */
    @Test
    public void testLongBoundaryValues() {
        FixedDelay fd = new FixedDelay(Long.MAX_VALUE, Long.MIN_VALUE);
        assertEquals(Long.MAX_VALUE, fd.nextDelay());
        assertEquals(Long.MIN_VALUE, fd.nextDelay());

        // subsequent calls keep returning the MIN_VALUE
        assertEquals(Long.MIN_VALUE, fd.nextDelay());
    }

    /**
     * The class implements {@link DelayStrategy}; exercising it through the
     * interface reference should produce identical results.
     */
    @Test
    public void testDelayStrategyInterfaceBehaviour() {
        DelayStrategy ds = new FixedDelay(7L, 9L);
        assertThat(ds.nextDelay(), is(7L));
        assertThat(ds.nextDelay(), is(9L));
        assertThat(ds.nextDelay(), is(9L));
    }

    /**
     * Multiple instances must be independent – each maintains its own state.
     */
    @Test
    public void testMultipleInstancesIndependence() {
        FixedDelay fd1 = new FixedDelay(1L, 2L);
        FixedDelay fd2 = new FixedDelay(3L, 4L);

        // first calls reflect each instance's initial delay
        assertEquals(1L, fd1.nextDelay());
        assertEquals(3L, fd2.nextDelay());

        // subsequent calls use each instance's own subsequent delay
        assertEquals(2L, fd1.nextDelay());
        assertEquals(4L, fd2.nextDelay());
    }
}
