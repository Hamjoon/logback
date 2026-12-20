package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isAppend_2_STest {

    @Test
    public void testIsAppend() {
        // Create a FileAppender instance (generic type can be Object)
        FileAppender<Object> appender = new FileAppender<>();

        // By default the appender should be in append mode
        assertTrue("Default append flag should be true", appender.isAppend());

        // Switch to non‑append mode and verify
        appender.setAppend(false);
        assertFalse("Append flag should be false after setAppend(false)", appender.isAppend());

        // Switch back to append mode and verify again
        appender.setAppend(true);
        assertTrue("Append flag should be true after setAppend(true)", appender.isAppend());
    }
}
