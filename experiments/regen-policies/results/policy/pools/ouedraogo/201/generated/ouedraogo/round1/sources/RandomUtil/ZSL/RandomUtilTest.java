package ch.qos.logback.core.testUtil;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import java.lang.reflect.Field;
import java.util.Random;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RandomUtil}.
 *
 * <p>The class under test contains two static methods that rely on a
 * {@link java.util.Random} instance held in a private static field.
 * To make the tests deterministic we replace that field via reflection with
 * a {@link Random} that is seeded with a known value.  After each test the
 * original Random instance is restored so that the tests are independent
 * and do not affect each other.</p>
 */
public class RandomUtilTest {

    /** Holds the original Random instance so we can restore it after each test. */
    private Random originalRandom;

    /** Reflective access to the private static {@code random} field of {@link RandomUtil}. */
    private static Field randomField;

    static {
        try {
            randomField = RandomUtil.class.getDeclaredField("random");
            randomField.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException("Unable to access RandomUtil.random field", e);
        }
    }

    /** Save the original Random before each test. */
    @Before
    public void captureOriginalRandom() throws IllegalAccessException {
        originalRandom = (Random) randomField.get(null);
    }

    /** Restore the original Random after each test to avoid side effects. */
    @After
    public void restoreOriginalRandom() throws IllegalAccessException {
        randomField.set(null, originalRandom);
    }

    /**
     * Helper that injects a {@link Random} instance into {@link RandomUtil}.
     */
    private void injectRandom(Random random) throws IllegalAccessException {
        randomField.set(null, random);
    }

    /**
     * Verify that {@code getRandomServerPort()} always returns a value
     * inside the documented range: [1024, 1024 + 20000).
     */
    @Test
    public void testGetRandomServerPortWithinRange() throws Exception {
        // Use a deterministic Random with a fixed seed.
        Random deterministicRandom = new Random(12345L);
        injectRandom(deterministicRandom);

        // Run the method many times to increase confidence.
        for (int i = 0; i < 1000; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertTrue("Port should be >= 1024", port >= 1024);
            assertTrue("Port should be < 21024 (1024+20000)", port < 1024 + 20000);
        }
    }

    /**
     * Verify that with a known seed the value returned by {@code getRandomServerPort()}
     * matches the expected calculation {@code random.nextInt(20000) + 1024}.
     */
    @Test
    public void testGetRandomServerPortDeterministic() throws Exception {
        long seed = 987654321L;
        Random sharedRandom = new Random(seed);
        Random expectedRandom = new Random(seed);

        // Inject the shared Random into RandomUtil.
        injectRandom(sharedRandom);

        // Compute the expected value using a separate Random with the same seed.
        int expectedPort = expectedRandom.nextInt(20000) + 1024;

        int actualPort = RandomUtil.getRandomServerPort();
        assertEquals("Port should be deterministic for a given seed", expectedPort, actualPort);
    }

    /**
     * Verify that {@code getPositiveInt()} never returns a negative number
     * for a large sample of random values.
     */
    @Test
    public void testGetPositiveIntNeverNegative() throws Exception {
        // Use a deterministic Random; the actual values are irrelevant,
        // we only care about the sign of the result.
        Random deterministicRandom = new Random(55555L);
        injectRandom(deterministicRandom);

        for (int i = 0; i < 1000; i++) {
            int value = RandomUtil.getPositiveInt();
            assertTrue("Returned value should be non‑negative", value >= 0);
        }
    }

    /**
     * With a known seed, verify that {@code getPositiveInt()} returns the absolute
     * value of the underlying {@code Random.nextInt()} (except for the rare
     * {@code Integer.MIN_VALUE} edge‑case, which retains its sign due to overflow).
     */
    @Test
    public void testGetPositiveIntDeterministic() throws Exception {
        long seed = 424242L;
        Random sharedRandom = new Random(seed);
        Random expectedRandom = new Random(seed);

        injectRandom(sharedRandom);

        // Get the raw value from the expected Random.
        int raw = expectedRandom.nextInt();
        int expected = (raw == Integer.MIN_VALUE) ? raw : Math.abs(raw);

        int actual = RandomUtil.getPositiveInt();
        assertEquals("Positive int should be the absolute value of the raw random int (except MIN_VALUE)", expected, actual);
    }

    /**
     * Special case test that demonstrates the behaviour when {@code Random.nextInt()}
     * yields {@link Integer#MIN_VALUE}.  The method under test cannot turn this
     * into a positive number because {@code -Integer.MIN_VALUE == Integer.MIN_VALUE}.
     * The test confirms this documented limitation.
     */
    @Test
    public void testGetPositiveIntWithMinValue() throws Exception {
        // Create a custom Random that returns Integer.MIN_VALUE on the first call.
        Random minValueRandom = new Random() {
            private static final long serialVersionUID = 1L;
            private boolean first = true;

            @Override
            public int nextInt() {
                if (first) {
                    first = false;
                    return Integer.MIN_VALUE;
                }
                // Subsequent calls delegate to the regular Random implementation.
                return super.nextInt();
            }
        };
        injectRandom(minValueRandom);

        int result = RandomUtil.getPositiveInt();
        // According to the implementation, MIN_VALUE stays negative.
        assertEquals("When Random.nextInt() returns Integer.MIN_VALUE, the method returns the same value", Integer.MIN_VALUE, result);
    }
}
