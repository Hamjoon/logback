package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Random;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RandomUtilTest {

    /** Keep a reference to the original Random instance so we can restore it after each test. */
    private Random originalRandom;

    /** Helper to replace the private static Random field inside RandomUtil via reflection. */
    private void setRandom(Random newRandom) throws Exception {
        java.lang.reflect.Field f = RandomUtil.class.getDeclaredField("random");
        f.setAccessible(true);
        f.set(null, newRandom);
    }

    @Before
    public void captureOriginalRandom() throws Exception {
        java.lang.reflect.Field f = RandomUtil.class.getDeclaredField("random");
        f.setAccessible(true);
        originalRandom = (Random) f.get(null);
    }

    @After
    public void restoreOriginalRandom() throws Exception {
        setRandom(originalRandom);
    }

    /* --------------------------------------------------------------
     *  Tests for getRandomServerPort()
     * -------------------------------------------------------------- */

    @Test
    public void testGetRandomServerPortWithinExpectedRange() {
        // Call the method many times to increase confidence that the range is respected.
        for (int i = 0; i < 10_000; i++) {
            int port = RandomUtil.getRandomServerPort();
            // According to the implementation: 1024 <= port <= 1024 + 19999 = 21023
            assertThat("Port should be >= 1024", port, greaterThanOrEqualTo(1024));
            assertThat("Port should be <= 21023", port, lessThanOrEqualTo(21023));
        }
    }

    /* --------------------------------------------------------------
     *  Tests for getPositiveInt()
     * -------------------------------------------------------------- */

    /** Simple Random that always returns a fixed int from nextInt(). */
    private static class FixedRandom extends Random {
        private final int fixedValue;

        FixedRandom(int fixedValue) {
            this.fixedValue = fixedValue;
        }

        @Override
        public int nextInt() {
            return fixedValue;
        }

        @Override
        public int nextInt(int bound) {
            // Not used by getPositiveInt(), but provide a deterministic implementation.
            return Math.abs(fixedValue) % bound;
        }
    }

    @Test
    public void testGetPositiveIntWithPositiveInput() throws Exception {
        setRandom(new FixedRandom(42));
        int result = RandomUtil.getPositiveInt();
        assertEquals("Positive input should be returned unchanged", 42, result);
    }

    @Test
    public void testGetPositiveIntWithZero() throws Exception {
        setRandom(new FixedRandom(0));
        int result = RandomUtil.getPositiveInt();
        assertEquals("Zero should be returned unchanged", 0, result);
    }

    @Test
    public void testGetPositiveIntWithNegativeInput() throws Exception {
        setRandom(new FixedRandom(-7));
        int result = RandomUtil.getPositiveInt();
        assertEquals("Negative input should be converted to its absolute value", 7, result);
    }

    @Test
    public void testGetPositiveIntWithMinValue() throws Exception {
        setRandom(new FixedRandom(Integer.MIN_VALUE));
        int result = RandomUtil.getPositiveInt();
        // Integer.MIN_VALUE cannot be represented as a positive int (its absolute value overflows),
        // so the method will return the same negative value. This is an edge‑case worth documenting.
        assertEquals("MIN_VALUE remains negative because -MIN_VALUE overflows", Integer.MIN_VALUE, result);
        assertTrue("Result should be negative for MIN_VALUE edge case", result < 0);
    }

    @Test
    public void testGetPositiveIntReturnsNonNegativeForTypicalValues() {
        // Use the default Random (which is already restored by @After) and sample many values.
        for (int i = 0; i < 10_000; i++) {
            int val = RandomUtil.getPositiveInt();
            // The only legitimate negative value is Integer.MIN_VALUE; all others must be >= 0.
            if (val != Integer.MIN_VALUE) {
                assertThat("Value should be non‑negative", val, greaterThanOrEqualTo(0));
            }
        }
    }
}
