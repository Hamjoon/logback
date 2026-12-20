package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getDiscardingThreshold_9_STest {

    @Test
    public void testGetDiscardingThreshold() {
        // Create a minimal concrete instance of the abstract AsyncAppenderBase
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation – we only need the object to exist for the test
            }
        };

        // 1. Verify the default discarding threshold (as defined in the class) is -1
        assertEquals("Default discarding threshold should be -1", -1, appender.getDiscardingThreshold());

        // 2. Change the threshold and verify the getter reflects the new value
        appender.setDiscardingThreshold(100);
        assertEquals("Discarding threshold should be updated to 100", 100, appender.getDiscardingThreshold());

        // 3. Edge case: set to Integer.MAX_VALUE and verify
        appender.setDiscardingThreshold(Integer.MAX_VALUE);
        assertEquals("Discarding threshold should handle Integer.MAX_VALUE", Integer.MAX_VALUE,
                appender.getDiscardingThreshold());
    }
}
