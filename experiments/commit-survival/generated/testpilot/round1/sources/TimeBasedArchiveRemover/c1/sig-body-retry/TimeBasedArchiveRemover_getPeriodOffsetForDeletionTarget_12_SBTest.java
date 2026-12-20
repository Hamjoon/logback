package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link TimeBasedArchiveRemover#getPeriodOffsetForDeletionTarget()}.
 *
 * The original test failed because:
 * <ul>
 *   <li>{@code TimeBasedArchiveRemover} does not have a no‑arg constructor – it requires a {@code FileNamePattern}
 *       and a {@code RollingCalendar}.</li>
 *   <li>The {@code maxHistory} field is {@code private}, not {@code protected}.</li>
 * </ul>
 *
 * This version creates a minimal subclass that calls the required super‑constructor with {@code null}
 * arguments (they are not used by the method under test) and sets {@code maxHistory} via reflection.
 */
public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_SBTest {

    /**
     * Subclass that simply forwards to the {@code TimeBasedArchiveRemover} constructor
     * and provides a public wrapper for the protected method.
     */
    private static class TestRemover extends TimeBasedArchiveRemover {

        TestRemover(int maxHistory) {
            // The real constructor needs a FileNamePattern and a RollingCalendar.
            // For the purpose of this test they can be {@code null} because
            // {@code getPeriodOffsetForDeletionTarget()} only depends on {@code maxHistory}.
            super(null, null);
            setMaxHistory(maxHistory);
        }

        /** Use reflection to set the private {@code maxHistory} field. */
        private void setMaxHistory(int maxHistory) {
            try {
                Field f = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
                f.setAccessible(true);
                f.setInt(this, maxHistory);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException("Unable to set maxHistory via reflection", e);
            }
        }

        /** Expose the protected method for the test. */
        int invokeGetPeriodOffsetForDeletionTarget() {
            return getPeriodOffsetForDeletionTarget();
        }
    }

    @Test
    public void testGetPeriodOffsetForDeletionTarget() {
        // Test a variety of maxHistory values, including the edge case 0.
        int[] maxHistories = {0, 1, 5, 10};

        for (int maxHistory : maxHistories) {
            TestRemover remover = new TestRemover(maxHistory);
            int expected = -maxHistory - 1;
            int actual = remover.invokeGetPeriodOffsetForDeletionTarget();

            assertEquals(
                "Period offset should be -maxHistory-1 for maxHistory = " + maxHistory,
                expected,
                actual
            );
        }
    }
}
