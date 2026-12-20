package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AsyncAppenderBase_setDiscardingThreshold_10_STest {

    @Test
    public void testSetDiscardingThreshold() throws Exception {
        // Create a minimal concrete AsyncAppenderBase instance
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // Set a specific discarding threshold
        int expectedThreshold = 57;
        appender.setDiscardingThreshold(expectedThreshold);

        // Use reflection to read the private field and verify it was set correctly
        Field discardingThresholdField = AsyncAppenderBase.class.getDeclaredField("discardingThreshold");
        discardingThresholdField.setAccessible(true);
        int actualThreshold = (int) discardingThresholdField.get(appender);

        assertEquals("The discardingThreshold field should be updated by setDiscardingThreshold",
                     expectedThreshold, actualThreshold);
    }
}
