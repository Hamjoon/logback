package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the protected {@code getPeriodOffsetForDeletionTarget()} method of
 * {@link TimeBasedArchiveRemover}. The method should return {@code -maxHistory - 1}.
 */
public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_SBTest {

    /**
     * Subclass that simply exposes the protected method for testing.
     */
    private static class TestRemover extends TimeBasedArchiveRemover {
        int exposeGetPeriodOffsetForDeletionTarget() {
            return super.getPeriodOffsetForDeletionTarget();
        }
    }

    @Test
    public void testGetPeriodOffsetForDeletionTarget() throws Exception {
        TestRemover remover = new TestRemover();

        // Use reflection to set the protected field 'maxHistory' because the
        // setter may not be present in all Logback versions.
        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);

        int[] testValues = {0, 5, 10, 42};
        for (int maxHistory : testValues) {
            maxHistoryField.setInt(remover, maxHistory);
            int expected = -maxHistory - 1;
            int actual = remover.exposeGetPeriodOffsetForDeletionTarget();
            assertEquals("Incorrect offset for maxHistory = " + maxHistory, expected, actual);
        }
    }
}
