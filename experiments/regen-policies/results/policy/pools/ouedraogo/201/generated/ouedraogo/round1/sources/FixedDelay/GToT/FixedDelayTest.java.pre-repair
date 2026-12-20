package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    /* -------------------------------------------------------------
     *  Public method signatures extracted from FixedDelay
     * -------------------------------------------------------------
     * 1. public FixedDelay(long initialDelay, long subsequentDelay)
     * 2. public FixedDelay(int delay)
     * 3. public long nextDelay()
     * ------------------------------------------------------------- */

    /** 
     * Basic use‑case: verify that the two‑argument constructor correctly
     * returns the initial delay on the first call and the subsequent
     * delay on all following calls.
     */
    @Test
    public void testTwoArgumentConstructorBasicBehaviour() {
        FixedDelay fd = new FixedDelay(100L, 200L);
        assertEquals("first call should return initialDelay", 100L, fd.nextDelay());
        assertEquals("second call should return subsequentDelay", 200L, fd.nextDelay());
        assertEquals("subsequent calls must keep returning subsequentDelay", 200L, fd.nextDelay());
    }

    /**
     * Verify that the single‑int constructor creates an instance where
     * both the initial and subsequent delays are equal to the supplied
     * value.
     */
    @Test
    public void testSingleIntConstructor() {
        FixedDelay fd = new FixedDelay(150);
        // all calls must return the same value
        for (int i = 0; i < 5; i++) {
            assertEquals("all calls should return the same fixed delay", 150L, fd.nextDelay());
        }
    }

    /**
     * Edge case: zero delays. The class does not forbid zero, so the
     * method should simply return 0 every time.
     */
    @Test
    public void testZeroDelays() {
        FixedDelay fd = new FixedDelay(0L, 0L);
        for (int i = 0; i < 3; i++) {
            assertEquals("zero delay must be returned unchanged", 0L, fd.nextDelay());
        }
    }

    /**
     * Edge case: negative delays. The implementation does not validate
     * the arguments, therefore negative values should be propagated
     * unchanged.
     */
    @Test
    public void testNegativeDelays() {
        FixedDelay fd = new FixedDelay(-10L, -20L);
        assertEquals("first call returns negative initialDelay", -10L, fd.nextDelay());
        assertEquals("subsequent calls return negative subsequentDelay", -20L, fd.nextDelay());
        assertEquals("subsequent calls continue returning negative subsequentDelay", -20L, fd.nextDelay());
    }

    /**
     * Edge case: very large long values (including Long.MAX_VALUE). This
     * ensures that no overflow occurs inside the class because it only
     * stores and returns the supplied values.
     */
    @Test
    public void testLargeLongValues() {
        FixedDelay fd = new FixedDelay(Long.MAX_VALUE, Long.MAX_VALUE - 1);
        assertEquals("initial delay should be Long.MAX_VALUE", Long.MAX_VALUE, fd.nextDelay());
        assertEquals("subsequent delay should be Long.MAX_VALUE - 1", Long.MAX_VALUE - 1, fd.nextDelay());
        assertEquals("subsequent delay must stay constant", Long.MAX_VALUE - 1, fd.nextDelay());
    }

    /**
     * Edge case: the int constructor with the maximum int value. The
     * int is implicitly widened to long, so the behaviour must be the
     * same as using the long constructor with the same numeric value.
     */
    @Test
    public void testIntConstructorWithMaxInt() {
        FixedDelay fd = new FixedDelay(Integer.MAX_VALUE);
        for (int i = 0; i < 3; i++) {
            assertEquals("fixed delay should equal Integer.MAX_VALUE as long", (long) Integer.MAX_VALUE, fd.nextDelay());
        }
    }

    /**
     * Stress test: invoke nextDelay many times to ensure the internal
     * state does not change after the first transition.
     */
    @Test
    public void testRepeatedCallsMaintainState() {
        FixedDelay fd = new FixedDelay(5L, 7L);
        assertEquals(5L, fd.nextDelay()); // first call – initial
        for (int i = 0; i < 100; i++) {
            assertEquals("after first call, delay must stay at subsequentDelay", 7L, fd.nextDelay());
        }
    }

    /**
     * Verify that the class complies with the DelayStrategy contract.
     * The object can be referenced via the interface and still behave
     * identically.
     */
    @Test
    public void testDelayStrategyInterfaceReference() {
        DelayStrategy ds = new FixedDelay(3L, 4L);
        assertEquals(3L, ds.nextDelay());
        assertEquals(4L, ds.nextDelay());
        assertEquals(4L, ds.nextDelay());
    }

    /**
     * Edge case: both initial and subsequent delays are the same but
     * provided via the two‑argument constructor. The behavior must be
     * indistinguishable from the single‑int constructor.
     */
    @Test
    public void testIdenticalInitialAndSubsequentDelays() {
        FixedDelay fd = new FixedDelay(42L, 42L);
        for (int i = 0; i < 4; i++) {
            assertEquals("when both delays are equal, every call returns that value", 42L, fd.nextDelay());
        }
    }
}
