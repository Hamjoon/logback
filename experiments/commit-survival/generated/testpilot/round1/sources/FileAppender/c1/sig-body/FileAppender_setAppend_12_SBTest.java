package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class FileAppender_setAppend_12_SBTest {

    @Test
    public void testSetAppend() throws Exception {
        // Create a FileAppender instance (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Access the private 'append' field via reflection
        Field appendField = FileAppender.class.getDeclaredField("append");
        appendField.setAccessible(true);

        // Default value (as defined in FileAppender) is true; verify it first
        boolean defaultAppend = (boolean) appendField.get(appender);
        assertTrue("Default append flag should be true", defaultAppend);

        // Set append to false and verify the field changes accordingly
        appender.setAppend(false);
        boolean afterSetFalse = (boolean) appendField.get(appender);
        assertFalse("Append flag should be false after setAppend(false)", afterSetFalse);

        // Set append back to true and verify again
        appender.setAppend(true);
        boolean afterSetTrue = (boolean) appendField.get(appender);
        assertTrue("Append flag should be true after setAppend(true)", afterSetTrue);
    }
}
