package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isPrudent_10_SBTest {

    @Test
    public void testIsPrudent() {
        // Create a FileAppender instance (raw type is acceptable for the test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default the prudent flag should be false
        assertFalse("Prudent should be false by default", appender.isPrudent());

        // Enable prudent mode and verify
        appender.setPrudent(true);
        assertTrue("Prudent should be true after setting to true", appender.isPrudent());

        // Disable prudent mode again and verify
        appender.setPrudent(false);
        assertFalse("Prudent should be false after setting to false", appender.isPrudent());
    }
}
