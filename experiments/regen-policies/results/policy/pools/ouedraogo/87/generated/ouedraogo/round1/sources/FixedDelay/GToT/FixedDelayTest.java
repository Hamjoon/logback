package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import ch.qos.logback.core.util.DelayStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    // -----------------------------------------------------------------------
    // 1. Extraction of public methods (including constructors)
    // -----------------------------------------------------------------------
    // Constructors
    //   FixedDelay(long initialDelay, long subsequentDelay)
    //   FixedDelay(int delay)                     // delegates to the 2‑arg ctor
    //
    // Public method
    //   long nextDelay()
    // -----------------------------------------------------------------------

    // -----------------------------------------------------------------------
    // 2. Basic functionality test cases
    // -----------------------------------------------------------------------

    @Test
    public void testTwoArgConstructor_FirstCallReturnsInitialDelay() {
        long initial = 123L;
        long subsequent = 456L;
        FixedDelay fd = new FixedDelay(initial, subsequent);
        assertEquals("First call should return the initial delay", initial, fd.nextDelay());
    }

    @Test
    public void testTwoArgConstructor_SubsequentCallsReturnSubsequentDelay() {
        long initial = 10L;
        long subsequent = 20L;
        FixedDelay fd = new FixedDelay(initial, subsequent);
        fd.nextDelay(); // consume initial
        assertEquals("Second call should return the subsequent delay", subsequent, fd.nextDelay());
        assertEquals("Third call should keep returning the subsequent delay", subsequent, fd.nextDelay());
    }

    @Test
    public void testIntConstructor_BehavesLikeTwoArgConstructor() {
        int delay = 42;
        FixedDelay fd = new FixedDelay(delay);
        // first call
        assertEquals("First call should return the supplied delay", delay, fd.nextDelay());
        // subsequent calls
        assertEquals("Second call should return the same delay", delay, fd.nextDelay());
        assertEquals("Third call should still return the same delay", delay, fd.nextDelay());
    }

    // -----------------------------------------------------------------------
    // 3. Edge‑case and exception‑handling identification
    // -----------------------------------------------------------------------
    // • Zero delays (initial = 0, subsequent = 0)
    // • Negative delays (initial < 0, subsequent > 0 and vice‑versa)
    // • Very large values (Long.MAX_VALUE, Integer.MAX_VALUE)
    // • Mixed sign values (initial negative, subsequent negative)
    // The class does not validate input, so it should simply return the
    // values it was constructed with.

    // -----------------------------------------------------------------------
    // 4. Edge‑case test cases
    // -----------------------------------------------------------------------

    @Test
    public void testZeroDelays() {
        FixedDelay fd = new FixedDelay(0L, 0L);
        assertEquals(0L, fd.nextDelay());
        assertEquals(0L, fd.nextDelay());
        assertEquals(0L, fd.nextDelay());
    }

    @Test
    public void testNegativeInitialPositiveSubsequent() {
        FixedDelay fd = new FixedDelay(-5L, 7L);
        assertEquals(-5L, fd.nextDelay());   // initial negative
        assertEquals(7L, fd.nextDelay());    // subsequent positive
        assertEquals(7L, fd.nextDelay());    // stays positive
    }

    @Test
    public void testPositiveInitialNegativeSubsequent() {
        FixedDelay fd = new FixedDelay(9L, -3L);
        assertEquals(9L, fd.nextDelay());    // initial positive
        assertEquals(-3L, fd.nextDelay());   // subsequent negative
        assertEquals(-3L, fd.nextDelay());   // stays negative
    }

    @Test
    public void testBothNegativeDelays() {
        FixedDelay fd = new FixedDelay(-10L, -20L);
        assertEquals(-10L, fd.nextDelay());
        assertEquals(-20L, fd.nextDelay());
        assertEquals(-20L, fd.nextDelay());
    }

    @Test
    public void testLargeDelays() {
        long max = Long.MAX_VALUE;
        FixedDelay fd = new FixedDelay(max, max);
        assertEquals(max, fd.nextDelay());
        assertEquals(max, fd.nextDelay());
        assertEquals(max, fd.nextDelay());
    }

    @Test
    public void testIntConstructorWithLargePositiveValue() {
        int large = Integer.MAX_VALUE;
        FixedDelay fd = new FixedDelay(large);
        assertEquals((long) large, fd.nextDelay());
        assertEquals((long) large, fd.nextDelay());
    }

    @Test
    public void testIntConstructorWithNegativeValue() {
        int negative = -100;
        FixedDelay fd = new FixedDelay(negative);
        assertEquals((long) negative, fd.nextDelay());
        assertEquals((long) negative, fd.nextDelay());
    }

    // -----------------------------------------------------------------------
    // 5. Combined test suite (all tests above are part of this class)
    // -----------------------------------------------------------------------
}
