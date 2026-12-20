package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isAppend_2_SBTest {

    @Test
    public void testIsAppend() {
        // Create a FileAppender instance (raw type is sufficient for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Verify default state (should be true according to Logback's default, but we test after explicit set)
        // Explicitly set append to true and verify
        appender.setAppend(true);
        assertTrue("Appender should report append = true after setAppend(true)", appender.isAppend());

        // Change to false and verify
        appender.setAppend(false);
        assertFalse("Appender should report append = false after setAppend(false)", appender.isAppend());
    }
}
