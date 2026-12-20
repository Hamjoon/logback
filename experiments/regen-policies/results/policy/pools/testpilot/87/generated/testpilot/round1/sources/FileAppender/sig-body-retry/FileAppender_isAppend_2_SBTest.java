package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isAppend_2_SBTest {

    @Test
    public void testIsAppend() {
        // Create a FileAppender instance (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default the append flag should be true (as defined in OutputStreamAppender)
        assertTrue("Default append flag should be true", appender.isAppend());

        // Set append to false and verify
        appender.setAppend(false);
        assertFalse("Append flag should be false after setAppend(false)", appender.isAppend());

        // Set append back to true and verify again
        appender.setAppend(true);
        assertTrue("Append flag should be true after setAppend(true)", appender.isAppend());
    }
}
