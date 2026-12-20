package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getDiscardingThreshold_9_STest {

    // Minimal concrete subclass of the abstract AsyncAppenderBase
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be instantiable for the test.
        }
    }

    @Test
    public void testGetDiscardingThreshold() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // The default discarding threshold defined by AsyncAppenderBase is -1
        // (meaning that discarding is disabled by default).
        assertEquals("Default discarding threshold should be -1", -1, appender.getDiscardingThreshold());

        // Change the threshold and verify the getter reflects the new value.
        int newThreshold = 256;
        appender.setDiscardingThreshold(newThreshold);
        assertEquals("Discarding threshold should reflect the value set via setDiscardingThreshold",
                     newThreshold, appender.getDiscardingThreshold());
    }
}
