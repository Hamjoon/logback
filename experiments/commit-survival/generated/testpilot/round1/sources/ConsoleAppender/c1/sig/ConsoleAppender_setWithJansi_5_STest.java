package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConsoleAppender#setWithJansi(boolean)}.
 *
 * The test verifies that the private {@code withJansi} flag is correctly
 * updated when the setter is invoked.  The flag is accessed via reflection
 * because it is not exposed through the public API.
 */
public class ConsoleAppender_setWithJansi_5_STest {

    @Test
    public void testSetWithJansi() throws Exception {
        // Create a fresh ConsoleAppender instance (type parameter is irrelevant for the test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Access the private 'withJansi' field via reflection
        Field withJansiField = ConsoleAppender.class.getDeclaredField("withJansi");
        withJansiField.setAccessible(true);

        // Initially the flag should be false (default value)
        assertFalse("withJansi should be false by default", (Boolean) withJansiField.get(appender));

        // Enable Jansi and verify the flag changes to true
        appender.setWithJansi(true);
        assertTrue("withJansi should be true after setWithJansi(true)", (Boolean) withJansiField.get(appender));

        // Disable Jansi again and verify the flag reverts to false
        appender.setWithJansi(false);
        assertFalse("withJansi should be false after setWithJansi(false)", (Boolean) withJansiField.get(appender));
    }
}
