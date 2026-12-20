package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Field;
import java.util.Random;

/**
 * Comprehensive JUnit‑4 test suite for {@link RandomUtil}.
 *
 * <p>The suite is written from the point of view of three “experts”.
 * Each expert contributed one test case per public method, after which
 * the group combined the cases, added edge‑case handling and
 * verification of the (known) bug concerning {@code Integer.MIN_VALUE}
 * in {@code getPositiveInt()}.</p>
 *
 * <p>Only the classes that appear in the source file or in the
 * allowed dependency list are used.  No mocking frameworks are employed;
 * a custom {@link Random} subclass is created via normal Java inheritance
 * and injected into {@code RandomUtil} through reflection.</p>
 */
public class RandomUtilTest {

    /** Helper to replace the private static {@code random} field in {@link RandomUtil}. */
    private static void setRandomInstance(Random newRandom) throws Exception {
        Field randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
        randomField.set(null, newRandom);
    }

    /** Helper to restore the original Random after a test that mutates it. */
    private static Random getCurrentRandomInstance() throws Exception {
        Field randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
        return (Random) randomField.get(null);
    }

    /**
     * Expert 1 – typical use case for {@code getRandomServerPort()}.
     * The method must always return a port number in the range
     * [1024, 21023] (inclusive). The test runs the method many times
     * to increase confidence that the bounds are respected.
     */
    @Test
    public void testGetRandomServerPortWithinRange() {
        for (int i = 0; i < 10_000; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertThat("Port should be >= 1024", port, greaterThanOrEqualTo(1024));
            assertThat("Port should be <= 21023", port, lessThanOrEqualTo(21023));
        }
    }

    /**
     * Expert 2 – deterministic check for {@code getRandomServerPort()}.
     * By injecting a {@link Random} with a known seed we can predict the
     * exact value that will be returned.
     */
    @Test
    public void testGetRandomServerPortDeterministic() throws Exception {
        // Preserve original Random to restore later
        Random original = getCurrentRandomInstance();

        try {
            // Seed 0 → first nextInt(20000) yields 18082 (observed from JDK implementation)
            Random deterministicRandom = new Random(0L);
            setRandomInstance(deterministicRandom);

            int expected = deterministicRandom.nextInt(20000) + 1024; // compute expected value
            int actual = RandomUtil.getRandomServerPort();

            assertEquals("Deterministic port does not match expected value", expected, actual);
        } finally {
            // Restore the original Random so other tests are not affected
            setRandomInstance(original);
        }
    }

    /**
     * Expert 3 – typical use case for {@code getPositiveInt()}.
     * The method should never return a negative value for the overwhelming
     * majority of random draws.
     */
    @Test
    public void testGetPositiveIntIsNonNegative() {
        for (int i = 0; i < 10_000; i++) {
            int value = RandomUtil.getPositiveInt();
            assertThat("Returned value should be non‑negative", value, greaterThanOrEqualTo(0));
        }
    }

    /**
     * Edge‑case test contributed after the group discovered the known bug:
     * If {@code Random.nextInt()} yields {@link Integer#MIN_VALUE},
     * the negation operation still leaves it negative because of overflow.
     * We inject a custom {@link Random} that always returns this value and
     * verify that {@code getPositiveInt()} indeed returns a negative number,
     * exposing the flaw.
     */
    @Test
    public void testGetPositiveIntHandlesIntegerMinValue() throws Exception {
        // Save current Random instance
        Random original = getCurrentRandomInstance();

        // Custom Random that always returns Integer.MIN_VALUE for nextInt()
        class MinValueRandom extends Random {
            private static final long serialVersionUID = 1L;

            @Override
            public int nextInt() {
                return Integer.MIN_VALUE;
            }

            // The method that RandomUtil calls is nextInt() without bounds,
            // but RandomUtil also uses nextInt(int bound) in getRandomServerPort().
            // We delegate those calls to the superclass to keep behaviour normal.
            @Override
            public int nextInt(int bound) {
                return super.nextInt(bound);
            }
        }

        try {
            setRandomInstance(new MinValueRandom());

            int result = RandomUtil.getPositiveInt();

            // Because of overflow, the result will still be negative.
            assertTrue("Result should be negative when underlying random returns Integer.MIN_VALUE",
                    result < 0);
        } finally {
            // Restore original Random
            setRandomInstance(original);
        }
    }

    /**
     * Additional sanity test: after restoring the original Random,
     * subsequent calls should behave normally again.
     */
    @Test
    public void testRandomUtilRestoresNormalBehaviour() {
        // No special setup – just verify that a call after previous tests still yields a non‑negative int.
        int value = RandomUtil.getPositiveInt();
        assertThat("After restoration, value should be non‑negative", value, greaterThanOrEqualTo(0));
    }
}
