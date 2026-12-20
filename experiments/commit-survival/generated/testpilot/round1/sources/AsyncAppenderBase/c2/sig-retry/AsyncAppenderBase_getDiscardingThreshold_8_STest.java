package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getDiscardingThreshold_8_STest {

    @Test
    public void testGetDiscardingThreshold() {
        // Create a minimal concrete AsyncAppenderBase instance.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing.
            }
        };

        // Verify the default discarding threshold (as defined in AsyncAppenderBase) is -1,
        // which indicates that discarding is disabled by default.
        assertEquals("Default discarding threshold should be -1", -1, appender.getDiscardingThreshold());

        // Change the threshold and verify the getter reflects the new value.
        int newThreshold = 123;
        appender.setDiscardingThreshold(newThreshold);
        assertEquals("Discarding threshold should match the value set via setDiscardingThreshold",
                     newThreshold, appender.getDiscardingThreshold());
    }
}
