package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_setMaxHistory_11_STest {

    @Test
    public void testSetMaxHistory() throws Exception {
        // Create the remover instance
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // Access the private fields that store the state
        java.lang.reflect.Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        java.lang.reflect.Field maxHistorySetField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistorySet");
        maxHistorySetField.setAccessible(true);

        // Verify the default state before any call
        int defaultMaxHistory = (int) maxHistoryField.get(remover);
        boolean defaultMaxHistorySet = (boolean) maxHistorySetField.get(remover);
        assertEquals("Default maxHistory should be UNBOUNDED_HISTORY",
                CoreConstants.UNBOUNDED_HISTORY, defaultMaxHistory);
        assertFalse("maxHistorySet flag should be false by default", defaultMaxHistorySet);

        // Set a positive maxHistory and verify the internal state changes accordingly
        remover.setMaxHistory(5);
        assertEquals("maxHistory should be updated to 5", 5, maxHistoryField.getInt(remover));
        assertTrue("maxHistorySet flag should be true after setMaxHistory", (boolean) maxHistorySetField.get(remover));

        // Set maxHistory to zero (edge case) and verify the state again
        remover.setMaxHistory(0);
        assertEquals("maxHistory should be updated to 0", 0, maxHistoryField.getInt(remover));
        assertTrue("maxHistorySet flag should remain true after subsequent calls", (boolean) maxHistorySetField.get(remover));
    }
}
