package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isAppend_2_SDTest {

    @Test
    public void testIsAppend() {
        // Create a FileAppender instance (generic type can be Object for the test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default Logback's FileAppender has append = true
        assertTrue("Default append should be true", appender.isAppend());

        // Change the append flag to false and verify
        appender.setAppend(false);
        assertFalse("Append should be false after setAppend(false)", appender.isAppend());

        // Change it back to true and verify again
        appender.setAppend(true);
        assertTrue("Append should be true after setAppend(true)", appender.isAppend());
    }
}
