package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FileAppender#setAppend(boolean)}.
 */
public class FileAppender_setAppend_12_SBTest {

    @Test
    public void testSetAppend() throws Exception {
        // Create a FileAppender instance (raw type is sufficient for the test)
        FileAppender<Object> appender = new FileAppender<>();

        // Access the private 'append' field via reflection
        Field appendField = FileAppender.class.getDeclaredField("append");
        appendField.setAccessible(true);

        // Verify the default value (logback defaults to true)
        assertTrue("Default append flag should be true", (Boolean) appendField.get(appender));

        // Change to false and verify
        appender.setAppend(false);
        assertFalse("Append flag should be false after setAppend(false)", (Boolean) appendField.get(appender));

        // Change back to true and verify
        appender.setAppend(true);
        assertTrue("Append flag should be true after setAppend(true)", (Boolean) appendField.get(appender));
    }
}
