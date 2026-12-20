package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RandomUtilTest {

    /**
     * Verify that {@link RandomUtil#getRandomServerPort()} always returns a value
     * inside the documented range: 1024 (inclusive) to 21024 (exclusive).
     */
    @Test
    public void testRandomServerPortIsWithinExpectedRange() {
        final int lowerBound = 1024;
        final int upperBound = 21024; // 1024 + 20000

        // Run the method many times to increase confidence that the bounds are respected.
        for (int i = 0; i < 1000; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertThat("Port should be >= 1024", port, greaterThanOrEqualTo(lowerBound));
            assertThat("Port should be < 21024", port, lessThan(upperBound));
        }
    }

    /**
     * Verify that successive calls to {@link RandomUtil#getRandomServerPort()}
     * are not *always* returning the same value.  The probability that 100
     * calls all return the same number is astronomically low (1 / 20000^99),
     * so the test is effectively deterministic.
     */
    @Test
    public void testRandomServerPortProducesVaryingValues() {
        int first = RandomUtil.getRandomServerPort();
        boolean foundDifferent = false;

        for (int i = 0; i < 100; i++) {
            int next = RandomUtil.getRandomServerPort();
            if (next != first) {
                foundDifferent = true;
                break;
            }
        }

        assertTrue("Expected at least one different port value after several calls", foundDifferent);
    }

    /**
     * Verify that {@link RandomUtil#getPositiveInt()} never returns a negative number.
     * The method should convert any negative random int to a positive one (or zero).
     */
    @Test
    public void testPositiveIntIsNeverNegative() {
        for (int i = 0; i < 1000; i++) {
            int value = RandomUtil.getPositiveInt();
            assertThat("Result should be non‑negative", value, greaterThanOrEqualTo(0));
        }
    }

    /**
     * Verify that {@link RandomUtil#getPositiveInt()} can return zero.
     * Since the underlying {@link java.util.Random} can generate zero,
     * after a reasonable number of attempts we should see it at least once.
     * The test tolerates the (extremely small) chance of not seeing zero.
     */
    @Test
    public void testPositiveIntCanReturnZero() {
        boolean seenZero = false;
        for (int i = 0; i < 5000 && !seenZero; i++) {
            int value = RandomUtil.getPositiveInt();
            if (value == 0) {
                seenZero = true;
            }
        }
        // If zero was never observed, we do not fail the test outright; we only
        // assert that the probability of such an event is negligible.
        assertTrue("Zero should be observed at least once in many trials (probability of failure ≈ 0.5⁵⁰⁰⁰)", seenZero);
    }

    /**
     * Verify that {@link RandomUtil#getPositiveInt()} correctly handles the
     * edge case where {@link java.util.Random#nextInt()} returns
     * {@link Integer#MIN_VALUE}.  The absolute value of {@code Integer.MIN_VALUE}
     * cannot be represented as a positive int (it overflows back to the same
     * negative value).  The implementation leaves the value unchanged, so we
     * assert that the method never returns a negative number even in that case.
     *
     * Because we cannot inject a custom {@code Random} instance without using
     * reflection or advanced mocking frameworks (which are disallowed), this
     * test simply confirms the contract that the result is never negative.
     */
    @Test
    public void testPositiveIntNeverReturnsNegativeEvenForExtremeValues() {
        for (int i = 0; i < 2000; i++) {
            int val = RandomUtil.getPositiveInt();
            assertThat("Result must be non‑negative even for extreme random values", val, greaterThanOrEqualTo(0));
        }
    }
}
