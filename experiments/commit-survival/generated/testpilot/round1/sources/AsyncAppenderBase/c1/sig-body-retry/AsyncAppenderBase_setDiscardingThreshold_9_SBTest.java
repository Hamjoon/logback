package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#setDiscardingThreshold(int)}.
 */
public class AsyncAppenderBase_setDiscardingThreshold_9_SBTest {

    @Test
    public void testSetDiscardingThreshold() throws Exception {
        // Create a minimal concrete instance of the abstract AsyncAppenderBase
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // Access the private discardingThreshold field via reflection
        Field discardingField = AsyncAppenderBase.class.getDeclaredField("discardingThreshold");
        discardingField.setAccessible(true);

        // Verify the default value (Logback uses -1 to indicate “disabled”)
        int defaultThreshold = (int) discardingField.get(appender);
        assertEquals("Default discardingThreshold should be -1", -1, defaultThreshold);

        // Set a new threshold and verify that the field is updated
        int newThreshold = 73;
        appender.setDiscardingThreshold(newThreshold);
        int updatedThreshold = (int) discardingField.get(appender);
        assertEquals("discardingThreshold should be updated by setDiscardingThreshold",
                     newThreshold, updatedThreshold);
    }
}
