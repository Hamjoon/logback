package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getDiscardingThreshold_8_STest {

    @Test
    public void testGetDiscardingThreshold() {
        // Create a minimal concrete AsyncAppenderBase instance for String events.
        AsyncAppenderBase<String> appender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No-op for testing purposes.
            }
        };

        // By default the discarding threshold should be -1 (as defined in AsyncAppenderBase).
        assertEquals("Default discarding threshold should be -1", -1, appender.getDiscardingThreshold());

        // Change the discarding threshold and verify the getter reflects the new value.
        int newThreshold = 123;
        appender.setDiscardingThreshold(newThreshold);
        assertEquals("Discarding threshold should reflect the value set via setter",
                newThreshold, appender.getDiscardingThreshold());
    }
}
