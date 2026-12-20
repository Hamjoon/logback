package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_setMaxFlushTime_12_STest {

    /**
     * Verify that {@link AsyncAppenderBase#setMaxFlushTime(int)} correctly updates the
     * internal {@code maxFlushTime} field which can be observed via {@code getMaxFlushTime()}.
     */
    @Test
    public void testSetMaxFlushTime() {
        // Create a minimal concrete AsyncAppenderBase for the test.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we are only interested in the setter/getter behaviour.
            }
        };

        // The default value is defined by the implementation (usually 1000 ms).
        int defaultValue = appender.getMaxFlushTime();

        // Change the max flush time to a custom value.
        int newValue = 5_000; // 5 seconds
        appender.setMaxFlushTime(newValue);

        // Verify that the getter now returns the new value.
        assertEquals("maxFlushTime should be updated to the value passed to setMaxFlushTime",
                newValue, appender.getMaxFlushTime());

        // Also ensure that the value really changed from the default.
        assertNotEquals("maxFlushTime should differ from the default after setting a new value",
                defaultValue, appender.getMaxFlushTime());
    }
}
