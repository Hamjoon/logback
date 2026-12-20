package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isPrudent_10_STest {

    @Test
    public void testIsPrudent() {
        // Create a FileAppender instance (raw type to avoid generic boilerplate)
        FileAppender<Object> appender = new FileAppender<>();

        // By default the prudent flag should be false
        assertFalse("Prudent flag should be false by default", appender.isPrudent());

        // Enable prudent mode and verify the getter reflects the change
        appender.setPrudent(true);
        assertTrue("Prudent flag should be true after setting it", appender.isPrudent());

        // Disable prudent mode again and verify
        appender.setPrudent(false);
        assertFalse("Prudent flag should be false after resetting it", appender.isPrudent());
    }
}
