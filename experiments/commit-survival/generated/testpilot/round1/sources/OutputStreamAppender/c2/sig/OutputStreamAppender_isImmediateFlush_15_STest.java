package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class OutputStreamAppender_isImmediateFlush_15_STest {

    @Test
    public void testIsImmediateFlush() {
        // Create an appender instance (raw type is sufficient for this test)
        OutputStreamAppender appender = new OutputStreamAppender();

        // By default Logback sets immediateFlush to true
        assertTrue("Immediate flush should be true by default", appender.isImmediateFlush());

        // Change the flag to false and verify the getter reflects the change
        appender.setImmediateFlush(false);
        assertFalse("Immediate flush should reflect the value set via setImmediateFlush(false)", appender.isImmediateFlush());

        // Change it back to true and verify again
        appender.setImmediateFlush(true);
        assertTrue("Immediate flush should reflect the value set via setImmediateFlush(true)", appender.isImmediateFlush());
    }
}
