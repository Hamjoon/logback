package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import ch.qos.logback.core.util.DelayStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    /*** 1. List of public members ***/
    // Constructors
    //   FixedDelay(long initialDelay, long subsequentDelay)
    //   FixedDelay(int delay)
    // Method
    //   long nextDelay()

    /*** 2. Basic functionality tests ***/

    @Test
    public void testNextDelayReturnsInitialThenSubsequent() {
        long initial = 100L;
        long subsequent = 200L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        // first call should return the initial delay
        assertEquals(initial, fd.nextDelay());

        // subsequent calls should always return the subsequent delay
        assertEquals(subsequent, fd.nextDelay());
        assertEquals(subsequent, fd.nextDelay());
    }

    @Test
    public void testIntConstructorUsesSameValueForAllCalls() {
        int delay = 42;
        FixedDelay fd = new FixedDelay(delay);

        // every call must return the same value
        assertEquals(delay, fd.nextDelay());
        assertEquals(delay, fd.nextDelay());
        assertEquals(delay, fd.nextDelay());
    }

    /*** 3. Edge‑case & special‑value tests ***/

    @Test
    public void testZeroDelays() {
        FixedDelay fd = new FixedDelay(0L, 0L);

        assertEquals(0L, fd.nextDelay());
        assertEquals(0L, fd.nextDelay());
        assertEquals(0L, fd.nextDelay());
    }

    @Test
    public void testNegativeDelays() {
        long initial = -10L;
        long subsequent = -20L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertEquals(initial, fd.nextDelay());
        assertEquals(subsequent, fd.nextDelay());
        // subsequent value should persist
        assertEquals(subsequent, fd.nextDelay());
    }

    @Test
    public void testLargeDelays() {
        long initial = 1L;
        long subsequent = Long.MAX_VALUE - 1;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertEquals(initial, fd.nextDelay());
        assertEquals(subsequent, fd.nextDelay());
        // subsequent value should stay the same even after many calls
        for (int i = 0; i < 5; i++) {
            assertEquals(subsequent, fd.nextDelay());
        }
    }

    @Test
    public void testInitialDelayEqualsSubsequentDelay() {
        long delay = 12345L;
        FixedDelay fd = new FixedDelay(delay, delay);

        // both calls return the same value
        assertEquals(delay, fd.nextDelay());
        assertEquals(delay, fd.nextDelay());
        assertEquals(delay, fd.nextDelay());
    }

    @Test
    public void testMultipleInstancesIndependence() {
        FixedDelay fd1 = new FixedDelay(10L, 20L);
        FixedDelay fd2 = new FixedDelay(30L, 40L);

        // fd1 should not be affected by fd2
        assertEquals(10L, fd1.nextDelay());
        assertEquals(30L, fd2.nextDelay());

        // second calls
        assertEquals(20L, fd1.nextDelay());
        assertEquals(40L, fd2.nextDelay());
    }

    /*** 4. No‑exception behavior (class does not throw) ***/
    // The class does not declare any checked exceptions, and constructors accept any long/int.
    // Therefore the only “exception” scenario is passing a value that could cause overflow
    // when used elsewhere – FixedDelay itself simply stores the value, so no exception is expected.
    // The following test confirms that no exception is thrown for extreme values.

    @Test
    public void testNoExceptionForExtremeValues() {
        // This should not throw any exception
        FixedDelay fd = new FixedDelay(Long.MIN_VALUE, Long.MAX_VALUE);
        assertEquals(Long.MIN_VALUE, fd.nextDelay());
        assertEquals(Long.MAX_VALUE, fd.nextDelay());
    }
}
