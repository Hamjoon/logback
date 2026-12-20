package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link TimeBasedArchiveRemover#setMaxHistory(int)}.
 * <p>
 * The original test failed because {@code TimeBasedArchiveRemover} does not have a
 * no‑arg constructor and {@code setContext} expects a {@code Context}, not a
 * {@code ContextAwareBase}.  The test now creates the required {@code FileNamePattern}
 * and {@code RollingCalendar} objects and supplies a proper {@code ContextBase}
 * instance.
 * </p>
 */
public class TimeBasedArchiveRemover_setMaxHistory_11_SBTest {

    @Test
    public void testSetMaxHistory() throws Exception {
        // Arrange: create a minimal context
        ContextBase context = new ContextBase();

        // Create the required collaborators for the remover
        FileNamePattern fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);
        RollingCalendar rollingCalendar = new RollingCalendar();

        // Construct the remover with the proper constructor
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        remover.setContext(context);

        // Act & Assert: set a series of values and verify the private field is updated
        int[] testValues = {0, 1, 5, 42, Integer.MAX_VALUE};

        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);

        for (int value : testValues) {
            remover.setMaxHistory(value);
            int actual = (int) maxHistoryField.get(remover);
            assertEquals("maxHistory should be set to " + value, value, actual);
        }
    }
}
