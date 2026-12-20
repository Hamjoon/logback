package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isPrudent_10_SBTest {

    @Test
    public void testIsPrudent() {
        // Create a FileAppender instance (raw type is sufficient for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Default value should be false
        assertFalse("Default prudent flag should be false", appender.isPrudent());

        // Set prudent to true and verify
        appender.setPrudent(true);
        assertTrue("Prudent flag should be true after setPrudent(true)", appender.isPrudent());

        // Set prudent back to false and verify
        appender.setPrudent(false);
        assertFalse("Prudent flag should be false after setPrudent(false)", appender.isPrudent());
    }
}
