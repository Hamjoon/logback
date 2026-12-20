package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class OutputStreamAppender_isImmediateFlush_15_STest {

    @Test
    public void testIsImmediateFlush() {
        // instantiate the appender (raw type is sufficient for this test)
        OutputStreamAppender appender = new OutputStreamAppender();

        // By default the appender should flush immediately
        assertTrue("Default immediateFlush should be true", appender.isImmediateFlush());

        // Change the flag to false and verify
        appender.setImmediateFlush(false);
        assertFalse("After setting to false, immediateFlush should be false", appender.isImmediateFlush());

        // Change the flag back to true and verify again
        appender.setImmediateFlush(true);
        assertTrue("After setting back to true, immediateFlush should be true", appender.isImmediateFlush());
    }
}
