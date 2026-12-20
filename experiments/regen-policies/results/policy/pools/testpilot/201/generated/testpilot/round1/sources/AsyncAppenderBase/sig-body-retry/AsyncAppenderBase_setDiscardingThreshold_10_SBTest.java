package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#setDiscardingThreshold(int)}.
 */
public class AsyncAppenderBase_setDiscardingThreshold_10_SBTest {

    @Test
    public void testSetDiscardingThreshold() throws Exception {
        // Create a minimal concrete AsyncAppenderBase instance.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we only need the base class behaviour.
            }
        };

        // Verify the default value (implementation detail – usually -1, meaning disabled).
        Field field = AsyncAppenderBase.class.getDeclaredField("discardingThreshold");
        field.setAccessible(true);
        int defaultThreshold = (int) field.get(appender);
        assertEquals("Default discardingThreshold should be -1", -1, defaultThreshold);

        // Set a new discarding threshold.
        int newThreshold = 12345;
        appender.setDiscardingThreshold(newThreshold);

        // Verify that the internal field was updated.
        int actualThreshold = (int) field.get(appender);
        assertEquals("discardingThreshold should be updated by setDiscardingThreshold",
                     newThreshold, actualThreshold);
    }
}
