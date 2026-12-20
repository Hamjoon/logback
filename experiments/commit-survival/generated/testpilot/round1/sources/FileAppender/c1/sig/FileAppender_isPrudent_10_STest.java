package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isPrudent_10_STest {

    @Test
    public void testIsPrudent() {
        // Create a FileAppender instance (raw type is sufficient for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default, prudent mode should be disabled
        assertFalse("Prudent mode should be false by default", appender.isPrudent());

        // Enable prudent mode and verify
        appender.setPrudent(true);
        assertTrue("Prudent mode should be true after setting it", appender.isPrudent());

        // Disable prudent mode again and verify
        appender.setPrudent(false);
        assertFalse("Prudent mode should be false after resetting it", appender.isPrudent());
    }
}
