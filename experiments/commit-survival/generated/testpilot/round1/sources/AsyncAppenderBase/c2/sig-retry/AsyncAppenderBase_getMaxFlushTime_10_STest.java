package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AsyncAppenderBase#getMaxFlushTime()}.
 */
public class AsyncAppenderBase_getMaxFlushTime_10_STest {

    /**
     * Verifies that the default value of {@code maxFlushTime} matches the
     * implementation (currently {@code 1000}) and that a value set via
     * {@code setMaxFlushTime(int)} is returned unchanged by {@code getMaxFlushTime()}.
     */
    @Test
    public void testGetMaxFlushTime() {
        // Create a minimal concrete AsyncAppenderBase instance.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we only need the object to be instantiable.
            }
        };

        // 1. Default value should be 1000 (as defined in AsyncAppenderBase).
        assertEquals("Default maxFlushTime should be 1000", 1000, appender.getMaxFlushTime());

        // 2. Set a custom value and verify the getter returns it.
        int customFlushTime = 1234;
        appender.setMaxFlushTime(customFlushTime);
        assertEquals("maxFlushTime should reflect the value set via setMaxFlushTime",
                     customFlushTime, appender.getMaxFlushTime());

        // 3. Change the value again to ensure the getter tracks updates.
        int anotherFlushTime = 5678;
        appender.setMaxFlushTime(anotherFlushTime);
        assertEquals("maxFlushTime should be updated after a second set",
                     anotherFlushTime, appender.getMaxFlushTime());
    }
}
