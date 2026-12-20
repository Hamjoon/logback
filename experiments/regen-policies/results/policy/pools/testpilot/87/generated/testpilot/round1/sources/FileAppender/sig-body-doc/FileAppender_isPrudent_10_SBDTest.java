package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isPrudent_10_SBDTest {

    @Test
    public void testIsPrudent() {
        // Create a FileAppender instance (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default, prudent mode should be disabled
        assertFalse("Prudent mode should be false by default", appender.isPrudent());

        // Enable prudent mode and verify
        appender.setPrudent(true);
        assertTrue("Prudent mode should be true after setPrudent(true)", appender.isPrudent());

        // Disable prudent mode again and verify
        appender.setPrudent(false);
        assertFalse("Prudent mode should be false after setPrudent(false)", appender.isPrudent());
    }
}
