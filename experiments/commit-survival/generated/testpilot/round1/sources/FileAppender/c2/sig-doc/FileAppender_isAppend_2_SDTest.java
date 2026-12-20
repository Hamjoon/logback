package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isAppend_2_SDTest {

    @Test
    public void testIsAppend() {
        // Create a FileAppender instance (raw type is sufficient for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default, the append flag should be true
        assertTrue("Default append value should be true", appender.isAppend());

        // Set append to false and verify
        appender.setAppend(false);
        assertFalse("Append value should be false after setAppend(false)", appender.isAppend());

        // Set append back to true and verify again
        appender.setAppend(true);
        assertTrue("Append value should be true after setAppend(true)", appender.isAppend());
    }
}
