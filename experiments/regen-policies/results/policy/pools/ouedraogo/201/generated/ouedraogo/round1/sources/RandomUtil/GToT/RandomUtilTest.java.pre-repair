package ch.qos.logback.core.testUtil;

// ---------------------------------------------------------------------------
//  Imports
// ---------------------------------------------------------------------------
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Random;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

// ---------------------------------------------------------------------------
//  Test class for {@link RandomUtil}
// ---------------------------------------------------------------------------
public class RandomUtilTest {

    // -----------------------------------------------------------------------
    //  Keep a reference to the original Random instance so we can restore it
    // -----------------------------------------------------------------------
    private Random originalRandom;

    /**
     * Saves the original {@code RandomUtil.random} field before each test.
     */
    @Before
    public void saveOriginalRandom() throws Exception {
        Field randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
        originalRandom = (Random) randomField.get(null);
    }

    /**
     * Restores the original {@code RandomUtil.random} field after each test
     * to avoid side‑effects between tests.
     */
    @After
    public void restoreOriginalRandom() throws Exception {
        setRandom(originalRandom);
    }

    // -----------------------------------------------------------------------
    //  Helper – replace the private static Random field with a custom instance
    // -----------------------------------------------------------------------
    private void setRandom(Random newRandom) throws Exception {
        Field randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
        randomField.set(null, newRandom);
    }

    // -----------------------------------------------------------------------
    //  1. Basic functional test for getRandomServerPort()
    // -----------------------------------------------------------------------
    @Test
    public void testGetRandomServerPortWithinExpectedRange() {
        // Call the method many times to be reasonably sure the range is respected.
        for (int i = 0; i < 1_000; i++) {
            int port = RandomUtil.getRandomServerPort();
            // According to the implementation:
            //   0 ≤ random.nextInt(20000) ≤ 19999
            //   returnedPort = that + 1024
            // Hence 1024 ≤ port ≤ 20999
            assertThat("Port should be >= 1024", port, greaterThanOrEqualTo(1024));
            assertThat("Port should be <= 20999", port, lessThanOrEqualTo(20999));
        }
    }

    // -----------------------------------------------------------------------
    //  2. Deterministic tests for getPositiveInt()
    // -----------------------------------------------------------------------

    /**
     * A tiny {@link Random} subclass that returns a pre‑defined value from
     * {@code nextInt()}.
     */
    private static class FixedRandom extends Random {
        private final int value;

        FixedRandom(int value) {
            this.value = value;
        }

        @Override
        public int nextInt() {
            return value;
        }

        // For the overload used in getRandomServerPort we never call it,
        // but we have to provide an implementation to satisfy the abstract
        // contract of Random (which defines it as concrete).
        @Override
        public int nextInt(int bound) {
            // Simple deterministic behaviour: always return the lower bound (0)
            return 0;
        }
    }

    @Test
    public void testGetPositiveIntWithPositiveNumber() throws Exception {
        setRandom(new FixedRandom(12345));
        int result = RandomUtil.getPositiveInt();
        assertEquals("Positive input should be returned unchanged", 12345, result);
    }

    @Test
    public void testGetPositiveIntWithZero() throws Exception {
        setRandom(new FixedRandom(0));
        int result = RandomUtil.getPositiveInt();
        assertEquals("Zero should be returned unchanged", 0, result);
    }

    @Test
    public void testGetPositiveIntWithNegativeNumber() throws Exception {
        setRandom(new FixedRandom(-9876));
        int result = RandomUtil.getPositiveInt();
        assertEquals("Negative input should be made positive", 9876, result);
    }

    @Test
    public void testGetPositiveIntWithIntegerMinValue() throws Exception {
        setRandom(new FixedRandom(Integer.MIN_VALUE));
        int result = RandomUtil.getPositiveInt();
        // Integer.MIN_VALUE cannot be negated (overflow), so the method
        // returns the same negative value – this is an edge case worth
        // documenting.
        assertEquals("Integer.MIN_VALUE remains unchanged due to overflow", Integer.MIN_VALUE, result);
        assertTrue("Result should still be negative (edge case)", result < 0);
    }

    // -----------------------------------------------------------------------
    //  3. Additional statistical sanity check for getPositiveInt()
    // -----------------------------------------------------------------------
    @Test
    public void testGetPositiveIntIsNeverNegativeExceptMinValue() {
        // Run many iterations with the default Random to see that the method
        // normally returns a non‑negative number.
        for (int i = 0; i < 10_000; i++) {
            int value = RandomUtil.getPositiveInt();
            // The only theoretical negative value is Integer.MIN_VALUE.
            // If we ever see a different negative number, the implementation
            // would be broken.
            if (value < 0) {
                assertEquals("Only Integer.MIN_VALUE can be negative", Integer.MIN_VALUE, value);
            }
        }
    }
}
