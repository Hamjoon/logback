package ch.qos.logback.core.testUtil;

// ---------------------------------------------------------------------------
// JUnit 4 test suite for {@link RandomUtil}.
// The suite contains three experts' test cases that together cover
// typical usage, edge‑cases and a known bug (handling of Integer.MIN_VALUE).
// ---------------------------------------------------------------------------

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Random;

import static org.junit.Assert.*;

public class RandomUtilTest {

    /** Keep a reference to the original Random instance so we can restore it after each test. */
    private Random originalRandom;

    /**
     * Replace the private static {@code Random random} field in {@link RandomUtil}
     * with the supplied {@code Random} implementation.
     *
     * @param replacement the Random instance that should be used by RandomUtil
     * @throws Exception if reflection fails
     */
    private void injectRandom(Random replacement) throws Exception {
        Field randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
        randomField.set(null, replacement);
    }

    @Before
    public void captureOriginalRandom() throws Exception {
        // store the original Random so we can put it back later
        Field randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
        originalRandom = (Random) randomField.get(null);
    }

    @After
    public void restoreOriginalRandom() throws Exception {
        // restore the original Random to avoid side‑effects for other tests
        injectRandom(originalRandom);
    }

    // -----------------------------------------------------------------------
    // Expert 1 – Typical use case for getRandomServerPort()
    // -----------------------------------------------------------------------
    @Test
    public void testGetRandomServerPortWithinValidRange() throws Exception {
        // FixedRandom will return the supplied numbers in order.
        // The numbers are chosen to be inside the bound (0‑19999) so we can
        // predict the resulting ports.
        FixedRandom deterministic = new FixedRandom(0, 19999, 10000);
        injectRandom(deterministic);

        // First call: 0  -> 1024
        assertEquals(1024, RandomUtil.getRandomServerPort());

        // Second call: 19999 -> 19999 + 1024 = 21023 (upper bound)
        assertEquals(21023, RandomUtil.getRandomServerPort());

        // Third call: 10000 -> 11024
        assertEquals(11024, RandomUtil.getRandomServerPort());
    }

    @Test
    public void testGetRandomServerPortNeverBelow1024OrAbove21023() throws Exception {
        // Use a Random that cycles through a range of values, including extremes.
        FixedRandom deterministic = new FixedRandom(-1, 0, 19998, 19999, 5000);
        injectRandom(deterministic);

        // The method uses nextInt(20000), which always yields a value between 0‑19999.
        // Even if our FixedRandom returns a negative number for the no‑arg nextInt(),
        // the overridden nextInt(int) will be called, so the result must stay in range.
        for (int i = 0; i < 5; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertTrue("Port should be >= 1024", port >= 1024);
            assertTrue("Port should be <= 21023", port <= 21023);
        }
    }

    // -----------------------------------------------------------------------
    // Expert 2 – Typical use case for getPositiveInt()
    // -----------------------------------------------------------------------
    @Test
    public void testGetPositiveIntConvertsNegativesToPositives() throws Exception {
        // Provide a mixture of negative and positive numbers.
        FixedRandom deterministic = new FixedRandom(-5, -123, 0, 42, 999);
        injectRandom(deterministic);

        // -5 -> 5
        assertEquals(5, RandomUtil.getPositiveInt());

        // -123 -> 123
        assertEquals(123, RandomUtil.getPositiveInt());

        // 0 stays 0
        assertEquals(0, RandomUtil.getPositiveInt());

        // 42 stays 42
        assertEquals(42, RandomUtil.getPositiveInt());

        // 999 stays 999
        assertEquals(999, RandomUtil.getPositiveInt());
    }

    // -----------------------------------------------------------------------
    // Expert 3 – Edge case / bug detection for getPositiveInt()
    // -----------------------------------------------------------------------
    @Test
    public void testGetPositiveIntWithIntegerMinValue() throws Exception {
        // Integer.MIN_VALUE = -2147483648. Negating it overflows and yields the same value.
        FixedRandom deterministic = new FixedRandom(Integer.MIN_VALUE);
        injectRandom(deterministic);

        int result = RandomUtil.getPositiveInt();

        // According to the current implementation the result will still be negative.
        // This test documents the bug so that it can be fixed in the library.
        assertEquals("Integer.MIN_VALUE should remain negative due to overflow", Integer.MIN_VALUE, result);
        assertTrue("Result is expected to be negative (demonstrating the bug)", result < 0);
    }

    // -----------------------------------------------------------------------
    // Helper class – a deterministic Random implementation.
    // -----------------------------------------------------------------------
    /**
     * A {@link Random} subclass that returns a predefined sequence of integers.
     * It overrides both {@code nextInt()} and {@code nextInt(int bound)}.
     * For the bounded version the returned value is taken modulo the supplied bound
     * to guarantee it respects the contract of {@code Random.nextInt(int)}.
     */
    private static class FixedRandom extends Random {
        private final int[] values;
        private int index = 0;

        FixedRandom(int... values) {
            this.values = values.clone();
        }

        private int nextValue() {
            if (index >= values.length) {
                // repeat the last value if we run out of supplied numbers
                return values[values.length - 1];
            }
            return values[index++];
        }

        @Override
        public int nextInt() {
            return nextValue();
        }

        @Override
        public int nextInt(int bound) {
            // bound is always positive according to Random's contract
            int raw = nextValue();
            // Ensure the result is within [0, bound)
            // Using Math.floorMod to correctly handle negative raw values.
            return Math.floorMod(raw, bound);
        }
    }
}
