package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class OutputStreamAppender_isImmediateFlush_16_SBTest {

    @Test
    public void testIsImmediateFlush() {
        // Create an appender instance (raw type is sufficient for this test)
        OutputStreamAppender<?> appender = new OutputStreamAppender<>();

        // By default Logback sets immediateFlush to true
        assertTrue("Default immediateFlush should be true", appender.isImmediateFlush());

        // Change the flag to false and verify
        appender.setImmediateFlush(false);
        assertFalse("After setting to false, immediateFlush should be false", appender.isImmediateFlush());

        // Change it back to true and verify again
        appender.setImmediateFlush(true);
        assertTrue("After setting back to true, immediateFlush should be true", appender.isImmediateFlush());
    }
}
