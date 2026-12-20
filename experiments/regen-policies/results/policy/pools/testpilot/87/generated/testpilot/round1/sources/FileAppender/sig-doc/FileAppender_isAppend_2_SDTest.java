package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isAppend_2_SDTest {

    @Test
    public void testIsAppend() {
        // Create a FileAppender instance (generic type is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default Logback's FileAppender should append to the file
        assertTrue("Default append value should be true", appender.isAppend());

        // Change the append flag to false and verify
        appender.setAppend(false);
        assertFalse("After setting append to false, isAppend() should return false", appender.isAppend());

        // Change the append flag back to true and verify again
        appender.setAppend(true);
        assertTrue("After setting append to true, isAppend() should return true", appender.isAppend());
    }
}
