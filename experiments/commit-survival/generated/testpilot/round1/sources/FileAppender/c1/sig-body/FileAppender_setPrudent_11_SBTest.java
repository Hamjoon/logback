package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FileAppender#setPrudent(boolean)}.
 */
public class FileAppender_setPrudent_11_SBTest {

    @Test
    public void testSetPrudent() throws Exception {
        // Create a FileAppender instance (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Access the private 'prudent' field via reflection
        Field prudentField = FileAppender.class.getDeclaredField("prudent");
        prudentField.setAccessible(true);

        // Verify the default value is false
        assertFalse("Prudent flag should be false by default", (Boolean) prudentField.get(appender));

        // Set the flag to true and verify
        appender.setPrudent(true);
        assertTrue("Prudent flag should be true after setPrudent(true)", (Boolean) prudentField.get(appender));

        // Set the flag back to false and verify again
        appender.setPrudent(false);
        assertFalse("Prudent flag should be false after setPrudent(false)", (Boolean) prudentField.get(appender));
    }
}
