package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#setDiscardingThreshold(int)}.
 */
public class AsyncAppenderBase_setDiscardingThreshold_9_STest {

    /**
     * Verifies that {@code setDiscardingThreshold} correctly updates the internal
     * {@code discardingThreshold} field. The field is private, so the test accesses it
     * via reflection.
     */
    @Test
    public void testSetDiscardingThreshold() throws Exception {
        // Create a minimal concrete instance of the abstract AsyncAppenderBase.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we only need the instance to test the setter.
            }
        };

        // Helper to read the private 'discardingThreshold' field.
        Field discardingThresholdField = AsyncAppenderBase.class.getDeclaredField("discardingThreshold");
        discardingThresholdField.setAccessible(true);

        // The default value should be -1 (as defined in the source code).
        int initialValue = (int) discardingThresholdField.get(appender);
        assertEquals("Initial discardingThreshold should be -1", -1, initialValue);

        // Set a new threshold and verify the field is updated.
        int newThreshold = 123;
        appender.setDiscardingThreshold(newThreshold);
        int updatedValue = (int) discardingThresholdField.get(appender);
        assertEquals(
                "discardingThreshold should be updated to the value passed to setDiscardingThreshold",
                newThreshold,
                updatedValue);
    }
}
