package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link TimeBasedArchiveRemover#setMaxHistory(int)}.
 */
public class TimeBasedArchiveRemover_setMaxHistory_11_STest {

    @Test
    public void testSetMaxHistory() throws Exception {
        // -----------------------------------------------------------------
        // Build the required constructor arguments for TimeBasedArchiveRemover
        // -----------------------------------------------------------------
        // A minimal Context implementation
        ContextBase context = new ContextBase();

        // A simple file name pattern – the actual pattern is irrelevant for this test
        FileNamePattern fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);

        // RollingCalendar has a public no‑arg constructor
        RollingCalendar rollingCalendar = new RollingCalendar();

        // Create the object under test using the proper constructor
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // ---------------------------------------------------------------
        // Access the private fields that store the state
        // ---------------------------------------------------------------
        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        Field maxHistorySetField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistorySet");
        maxHistorySetField.setAccessible(true);

        // Verify the default state (no maxHistory set)
        int defaultMaxHistory = (int) maxHistoryField.get(remover);
        boolean defaultMaxHistorySet = (boolean) maxHistorySetField.get(remover);
        assertEquals("Default maxHistory should be UNBOUNDED_HISTORY",
                CoreConstants.UNBOUNDED_HISTORY, defaultMaxHistory);
        assertFalse("maxHistorySet should be false by default", defaultMaxHistorySet);

        // Call setMaxHistory with an illegal (negative) value – state must stay unchanged
        remover.setMaxHistory(-5);
        int afterNegativeMaxHistory = (int) maxHistoryField.get(remover);
        boolean afterNegativeMaxHistorySet = (boolean) maxHistorySetField.get(remover);
        assertEquals("maxHistory must remain unchanged after negative input",
                CoreConstants.UNBOUNDED_HISTORY, afterNegativeMaxHistory);
        assertFalse("maxHistorySet must remain false after negative input",
                afterNegativeMaxHistorySet);

        // Call setMaxHistory with a valid positive value – state must be updated
        int validHistory = 7;
        remover.setMaxHistory(validHistory);
        int afterValidMaxHistory = (int) maxHistoryField.get(remover);
        boolean afterValidMaxHistorySet = (boolean) maxHistorySetField.get(remover);
        assertEquals("maxHistory should be updated to the supplied value", validHistory, afterValidMaxHistory);
        assertTrue("maxHistorySet should be true after a valid call", afterValidMaxHistorySet);
    }
}
