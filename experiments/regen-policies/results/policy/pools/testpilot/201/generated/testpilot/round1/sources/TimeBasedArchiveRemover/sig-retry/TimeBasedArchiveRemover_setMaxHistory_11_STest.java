package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedArchiveRemover#setMaxHistory(int)}.
 */
public class TimeBasedArchiveRemover_setMaxHistory_11_STest {

    @Test
    public void testSetMaxHistory() throws Exception {
        // The constructor of TimeBasedArchiveRemover requires a FileNamePattern and a RollingCalendar.
        // For the purpose of this test we can safely pass null values because the fields we
        // are interested in (maxHistory and maxHistorySet) are independent of those arguments.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(null, null);

        // Access the private fields we need to verify
        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        Field maxHistorySetField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistorySet");
        maxHistorySetField.setAccessible(true);

        // Initial state assertions
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, maxHistoryField.getInt(remover));
        assertFalse(maxHistorySetField.getBoolean(remover));

        // 1. Positive maxHistory value
        remover.setMaxHistory(5);
        assertEquals(5, maxHistoryField.getInt(remover));
        assertTrue(maxHistorySetField.getBoolean(remover));

        // 2. Negative maxHistory value – should reset to UNBOUNDED_HISTORY
        remover.setMaxHistory(-3);
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, maxHistoryField.getInt(remover));
        // The flag stays true once set, even if the value is reset to UNBOUNDED_HISTORY
        assertTrue(maxHistorySetField.getBoolean(remover));
    }
}
