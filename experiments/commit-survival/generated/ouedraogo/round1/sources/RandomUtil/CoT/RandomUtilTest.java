package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Random;

import static org.junit.Assert.*;

public class RandomUtilTest {

    // ----------------------------------------------------------------------
    // Helper to replace the private static Random instance inside RandomUtil
    // ----------------------------------------------------------------------
    private Random originalRandom;

    private void setRandomInstance(Random newRandom) throws Exception {
        Field field = RandomUtil.class.getDeclaredField("random");
        field.setAccessible(true);
        field.set(null, newRandom);
    }

    @Before
    public void saveOriginalRandom() throws Exception {
        Field field = RandomUtil.class.getDeclaredField("random");
        field.setAccessible(true);
        originalRandom = (Random) field.get(null);
    }

    @After
    public void restoreOriginalRandom() throws Exception {
        setRandomInstance(originalRandom);
    }

    // ----------------------------------------------------------------------
    // 1. Basic functional tests
    // ----------------------------------------------------------------------

    /**
     * Verify that getRandomServerPort() always returns a value inside the
     * documented range: [1024, 1024 + 20000 - 1] i.e. [1024, 21023].
     */
    @Test
    public void testGetRandomServerPortInRange() {
        for (int i = 0; i < 10_000; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertTrue("Port should be >= 1024", port >= 1024);
            assertTrue("Port should be <= 21023", port <= 21023);
        }
    }

    /**
     * Deterministic test: replace the internal Random with a known‑seed instance
     * and check that the calculated port matches the expected value.
     */
    @Test
    public void testGetRandomServerPortDeterministic() throws Exception {
        Random deterministicRandom = new Random(0L); // fixed seed
        setRandomInstance(deterministicRandom);

        int expected = deterministicRandom.nextInt(20000) + 1024;
        int actual = RandomUtil.getRandomServerPort();

        assertEquals("Port should match deterministic calculation", expected, actual);
    }

    /**
     * Verify that getPositiveInt() never returns a negative number for a large
     * sample of random values.
     */
    @Test
    public void testGetPositiveIntNonNegative() {
        for (int i = 0; i < 10_000; i++) {
            int val = RandomUtil.getPositiveInt();
            assertTrue("Result should be non‑negative", val >= 0);
        }
    }

    // ----------------------------------------------------------------------
    // 2. Edge‑case / exception handling tests
    // ----------------------------------------------------------------------

    /**
     * The absolute value of Integer.MIN_VALUE cannot be represented as a
     * positive int (it overflows). The implementation returns the same
     * negative value. This test captures that edge case.
     */
    @Test
    public void testGetPositiveIntWithIntegerMinValue() throws Exception {
        // Custom Random that always returns Integer.MIN_VALUE
        Random minValueRandom = new Random() {
            @Override
            public int nextInt() {
                return Integer.MIN_VALUE;
            }
        };
        setRandomInstance(minValueRandom);

        int result = RandomUtil.getPositiveInt();

        // According to the current implementation the result will be Integer.MIN_VALUE
        assertEquals("When Random yields Integer.MIN_VALUE the method returns the same value",
                Integer.MIN_VALUE, result);
    }

    /**
     * Verify correct handling of a negative number that is NOT Integer.MIN_VALUE.
     * Example: -1 should become 1.
     */
    @Test
    public void testGetPositiveIntNegativesBecomePositive() throws Exception {
        Random controlledRandom = new Random() {
            private final int[] values = { -1, -123456 };
            private int index = 0;

            @Override
            public int nextInt() {
                int v = values[index % values.length];
                index++;
                return v;
            }
        };
        setRandomInstance(controlledRandom);

        int first = RandomUtil.getPositiveInt();
        int second = RandomUtil.getPositiveInt();

        assertEquals("Negated -1 should become 1", 1, first);
        assertEquals("Negated -123456 should become 123456", 123456, second);
    }

    /**
     * Verify that the method works correctly when Random returns zero.
     */
    @Test
    public void testGetPositiveIntZero() throws Exception {
        Random zeroRandom = new Random() {
            @Override
            public int nextInt() {
                return 0;
            }
        };
        setRandomInstance(zeroRandom);

        int result = RandomUtil.getPositiveInt();
        assertEquals("Zero should stay zero", 0, result);
    }

    // ----------------------------------------------------------------------
    // 3. Public method signature list (documented for completeness)
    // ----------------------------------------------------------------------
    // public static int getRandomServerPort()
    // public static int getPositiveInt()
}
