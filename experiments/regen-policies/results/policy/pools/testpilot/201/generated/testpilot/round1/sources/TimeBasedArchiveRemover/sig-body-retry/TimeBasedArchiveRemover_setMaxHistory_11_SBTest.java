package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_setMaxHistory_11_SBTest {

    /**
     * Helper that reads the {@code maxHistory} field (which may be private or package‑private)
     * via reflection. This makes the test robust against visibility changes in the
     * {@link TimeBasedArchiveRemover} implementation.
     */
    private static int getMaxHistory(TimeBasedArchiveRemover remover) {
        try {
            Field f = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
            f.setAccessible(true);
            return (int) f.get(remover);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access maxHistory field", e);
        }
    }

    @Test
    public void testSetMaxHistory() {
        // Arrange: create a new remover instance with the required constructor arguments
        FileNamePattern fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log");
        RollingCalendar rollingCalendar = new RollingCalendar();
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // The default maxHistory should be UNBOUNDED_HISTORY as defined by CoreConstants
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, getMaxHistory(remover));

        // Act & Assert: set a positive maxHistory value and verify it is stored correctly
        remover.setMaxHistory(7);
        assertEquals(7, getMaxHistory(remover));

        // Act & Assert: set zero (meaning no history) and verify
        remover.setMaxHistory(0);
        assertEquals(0, getMaxHistory(remover));

        // Act & Assert: set a negative value (the method does not guard against it,
        // so the internal state should reflect the exact value passed)
        remover.setMaxHistory(-3);
        assertEquals(-3, getMaxHistory(remover));
    }
}
