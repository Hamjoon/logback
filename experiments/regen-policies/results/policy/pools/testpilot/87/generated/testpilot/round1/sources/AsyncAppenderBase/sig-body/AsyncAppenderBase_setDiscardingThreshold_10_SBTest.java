package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class AsyncAppenderBase_setDiscardingThreshold_10_SBTest {

    @Test
    public void testSetDiscardingThreshold() throws Exception {
        // Create a minimal concrete AsyncAppenderBase instance
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }
        };

        // First set a positive threshold and verify the internal field
        appender.setDiscardingThreshold(123);
        Field discardingField = AsyncAppenderBase.class.getDeclaredField("discardingThreshold");
        discardingField.setAccessible(true);
        int storedValue = (int) discardingField.get(appender);
        assertEquals("Discarding threshold should be set to 123", 123, storedValue);

        // Then set a negative threshold (the method does not validate) and verify again
        appender.setDiscardingThreshold(-7);
        int storedNegative = (int) discardingField.get(appender);
        assertEquals("Discarding threshold should be set to -7", -7, storedNegative);
    }
}
