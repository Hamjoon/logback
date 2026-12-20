package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getDiscardingThreshold_8_SBTest {

    // Minimal concrete implementation of the abstract AsyncAppenderBase
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op for testing purposes
        }
    }

    @Test
    public void testGetDiscardingThreshold() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Verify the default discarding threshold (as defined by Logback, -1 means "no discarding")
        int defaultThreshold = appender.getDiscardingThreshold();
        assertEquals("Default discarding threshold should be -1", -1, defaultThreshold);

        // Change the discarding threshold and verify the getter reflects the new value
        int newThreshold = 42;
        appender.setDiscardingThreshold(newThreshold);
        assertEquals("Discarding threshold should reflect the value set via setter",
                newThreshold, appender.getDiscardingThreshold());
    }
}
