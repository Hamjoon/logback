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
        // Create a FileAppender instance (generic type can be Object)
        FileAppender<Object> appender = new FileAppender<>();

        // Use reflection to access the protected 'append' field
        Field appendField = FileAppender.class.getDeclaredField("append");
        appendField.setAccessible(true);

        // Default value (implementation dependent) – we don't assert it,
        // we only verify that setAppend changes it as expected.

        // Set append to false and verify
        appender.setAppend(false);
        boolean valueAfterFalse = (boolean) appendField.get(appender);
        assertFalse("append should be false after setAppend(false)", valueAfterFalse);

        // Set append to true and verify
        appender.setAppend(true);
        boolean valueAfterTrue = (boolean) appendField.get(appender);
        assertTrue("append should be true after setAppend(true)", valueAfterTrue);
    }
}
