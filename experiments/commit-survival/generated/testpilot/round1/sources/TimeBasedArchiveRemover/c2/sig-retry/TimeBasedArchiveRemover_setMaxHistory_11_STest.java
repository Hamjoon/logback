package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedArchiveRemover#setMaxHistory(int)}.
 */
public class TimeBasedArchiveRemover_setMaxHistory_11_STest {

    @Test
    public void testSetMaxHistory() throws Exception {
        // Arrange: create the remover instance.
        // The constructor of TimeBasedArchiveRemover requires a FileNamePattern and a RollingCalendar.
        // For the purpose of this test we can safely pass null values because setMaxHistory()
        // does not depend on them.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(null, null);

        // Act: set a specific maxHistory value.
        int expected = 7;
        remover.setMaxHistory(expected);

        // Assert: the private field "maxHistory" should now hold the expected value.
        // Use reflection because the field is not exposed via a public getter.
        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        int actual = (int) maxHistoryField.get(remover);
        assertEquals("maxHistory should be set to the value passed to setMaxHistory()", expected, actual);
    }
}
