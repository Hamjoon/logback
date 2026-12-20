package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class OutputStreamAppender_isImmediateFlush_15_STest {

    @Test
    public void testIsImmediateFlush() {
        // Create an appender instance (generic type can be Object for this test)
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();

        // By default the immediateFlush flag should be true
        assertTrue("Default immediateFlush should be true", appender.isImmediateFlush());

        // Change the flag to false and verify
        appender.setImmediateFlush(false);
        assertFalse("immediateFlush should be false after setter", appender.isImmediateFlush());

        // Change it back to true and verify again
        appender.setImmediateFlush(true);
        assertTrue("immediateFlush should be true after resetting", appender.isImmediateFlush());
    }
}
