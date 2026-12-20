package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setAppend_12_SBTest {

    @Test
    public void testSetAppend() {
        // Create a FileAppender instance (raw type is sufficient for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Default value of 'append' is true in Logback; verify the setter changes it
        appender.setAppend(true);
        assertTrue("Appender should report append=true after setAppend(true)", appender.isAppend());

        // Change to false and verify
        appender.setAppend(false);
        assertFalse("Appender should report append=false after setAppend(false)", appender.isAppend());

        // Toggle back to true to ensure the setter can be called repeatedly
        appender.setAppend(true);
        assertTrue("Appender should report append=true after second setAppend(true)", appender.isAppend());
    }
}
