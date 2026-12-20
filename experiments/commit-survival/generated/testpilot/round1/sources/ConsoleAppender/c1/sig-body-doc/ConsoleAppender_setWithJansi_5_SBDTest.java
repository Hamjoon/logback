package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConsoleAppender#setWithJansi(boolean)}.
 */
public class ConsoleAppender_setWithJansi_5_SBDTest {

    @Test
    public void testSetWithJansi() throws Exception {
        // Create a fresh ConsoleAppender instance.
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default the flag should be false.
        assertFalse("Default withJansi should be false", getWithJansiFlag(appender));

        // Enable JANSI and verify the internal flag changes.
        appender.setWithJansi(true);
        assertTrue("withJansi should be true after setting to true", getWithJansiFlag(appender));

        // Disable JANSI again and verify.
        appender.setWithJansi(false);
        assertFalse("withJansi should be false after setting to false", getWithJansiFlag(appender));
    }

    /**
     * Uses reflection to read the private {@code withJansi} field from {@link ConsoleAppender}.
     *
     * @param appender the appender instance
     * @return the current value of the {@code withJansi} flag
     * @throws Exception if reflection fails
     */
    private static boolean getWithJansiFlag(ConsoleAppender<?> appender) throws Exception {
        Field field = ConsoleAppender.class.getDeclaredField("withJansi");
        field.setAccessible(true);
        return field.getBoolean(appender);
    }
}
