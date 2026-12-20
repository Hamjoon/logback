package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.TimeZone;

/**
 * Tests the protected {@code getPeriodOffsetForDeletionTarget()} method of
 * {@link TimeBasedArchiveRemover}. The method should return {@code -maxHistory - 1}.
 */
public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_SBTest {

    /**
     * Subclass that simply exposes the protected method for testing.
     * It supplies the required constructor arguments for {@link TimeBasedArchiveRemover}.
     */
    private static class TestRemover extends TimeBasedArchiveRemover {

        private static final FileNamePattern DUMMY_PATTERN =
                new FileNamePattern("log-%d{yyyy-MM-dd}.txt");

        private static final RollingCalendar DUMMY_CALENDAR =
                new RollingCalendar(DUMMY_PATTERN, TimeZone.getDefault());

        TestRemover() {
            super(DUMMY_PATTERN, DUMMY_CALENDAR);
        }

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
