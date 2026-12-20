package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isPrudent_10_STest {

    @Test
    public void testIsPrudent() {
        // Create a FileAppender instance (generic type can be Object for the test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default the prudent flag should be false
        assertFalse("Prudent flag should be false by default", appender.isPrudent());

        // Enable prudent mode and verify the flag changes
        appender.setPrudent(true);
        assertTrue("Prudent flag should be true after setPrudent(true)", appender.isPrudent());

        // Disable prudent mode again and verify
        appender.setPrudent(false);
        assertFalse("Prudent flag should be false after setPrudent(false)", appender.isPrudent());
    }
}
