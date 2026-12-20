package ch.qos.logback.core.testUtil;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Random;

/**
 * Comprehensive JUnit‑4 test suite for {@link RandomUtil}.
 *
 * <p>This suite validates:
 * <ul>
 *   <li>that {@code getRandomServerPort()} always returns a value in the expected range
 *       (1024 ≤ port < 1024 + 20000).</li>
 *   <li>that repeated invocations explore both low and high parts of that range.</li>
 *   <li>that {@code getPositiveInt()} never returns a negative number under normal
 *       random conditions.</li>
 *   <li>the edge‑case where {@code Random.nextInt()} yields {@link Integer#MIN_VALUE},
 *       which cannot be negated and therefore remains negative – a known limitation
 *       of the implementation.</li>
 * </ul>
 *
 * <p>The test that forces {@code Integer.MIN_VALUE} uses a custom {@code Random}
 * subclass and reflection to replace the private static {@code random} field inside
 * {@code RandomUtil}.  The original {@code Random} instance is restored after the
 * test to avoid side‑effects on other tests.</p>
 */
public class RandomUtilTest {

    private static final int PORT_LOWER_BOUND = 1024;
    private static final int PORT_UPPER_BOUND = 1024 + 20000; // exclusive

    /**
     * Verify that every port produced by {@code getRandomServerPort()} lies
     * within the documented interval.
     */
    @Test
    public void testGetRandomServerPortRange() {
        for (int i = 0; i < 10_000; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertTrue("Port should be >= " + PORT_LOWER_BOUND, port >= PORT_LOWER_BOUND);
            assertTrue("Port should be < " + PORT_UPPER_BOUND, port < PORT_UPPER_BOUND);
        }
    }

    /**
     * Roughly check that the method can return both low and high values.
     * Running the method many times makes it extremely likely that the
     * full span is exercised.
     */
    @Test
    public void testGetRandomServerPortSpreadsAcrossRange() {
        int minSeen = Integer.MAX_VALUE;
        int maxSeen = Integer.MIN_VALUE;

        for (int i = 0; i < 20_000; i++) {
            int port = RandomUtil.getRandomServerPort();
            if (port < minSeen) minSeen = port;
            if (port > maxSeen) maxSeen = port;
        }

        // The observed extremes should be comfortably inside the allowed range.
        assertTrue("Minimum observed port should be near the lower bound", minSeen <= PORT_LOWER_BOUND + 500);
        assertTrue("Maximum observed port should be near the upper bound", maxSeen >= PORT_UPPER_BOUND - 500);
    }

    /**
     * Under normal random conditions the method must never return a negative value.
     */
    @Test
    public void testGetPositiveIntNeverNegative() {
        for (int i = 0; i < 10_000; i++) {
            int value = RandomUtil.getPositiveInt();
            assertTrue("Returned value should be non‑negative", value >= 0);
        }
    }

    /**
     * Force {@code Random.nextInt()} to return {@link Integer#MIN_VALUE}
     * and verify the behaviour of {@code getPositiveInt()}.
     *
     * The implementation cannot turn {@code Integer.MIN_VALUE} into a
     * positive number because {@code -Integer.MIN_VALUE == Integer.MIN_VALUE}.
     * This test documents that edge case.
     */
    @Test
    public void testGetPositiveIntHandlesIntegerMinValue() throws Exception {
        // Preserve the original Random instance.
        Field randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
        Random originalRandom = (Random) randomField.get(null);

        // Custom Random that returns Integer.MIN_VALUE on the first call to nextInt().
        class MinValueRandom extends Random {
            private static final long serialVersionUID = 1L;
            private boolean firstCall = true;

            @Override
            public int nextInt() {
                if (firstCall) {
                    firstCall = false;
                    return Integer.MIN_VALUE;
                }
                // After the first call delegate to a regular Random to avoid endless loops.
                return super.nextInt();
            }

            // The other overloads are not used by getPositiveInt(), but we provide a simple delegate.
            @Override
            public int nextInt(int bound) {
                return super.nextInt(bound);
            }
        }

        try {
            // Inject the custom Random.
            randomField.set(null, new MinValueRandom());

            int result = RandomUtil.getPositiveInt();

            // According to the implementation, the result will still be Integer.MIN_VALUE.
            assertEquals("When Random returns Integer.MIN_VALUE the method should return the same value",
                         Integer.MIN_VALUE, result);
            assertTrue("Result should be negative for this edge case", result < 0);
        } finally {
            // Restore the original Random instance to avoid contaminating other tests.
            randomField.set(null, originalRandom);
        }
    }
}
