package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#setMaxFlushTime(int)}.
 */
public class AsyncAppenderBase_setMaxFlushTime_11_STest {

    @Test
    public void testSetMaxFlushTime() throws Exception {
        // Create a concrete instance of AsyncAppenderBase (it is abstract, so we use an anonymous subclass)
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {};

        // Verify the default value (Logback defaults to 1000 ms if not set)
        Field maxFlushTimeField = AsyncAppenderBase.class.getDeclaredField("maxFlushTime");
        maxFlushTimeField.setAccessible(true);
        int defaultValue = (int) maxFlushTimeField.get(appender);
        assertEquals("Default maxFlushTime should be 1000", 1000, defaultValue);

        // Set a new max flush time
        int newValue = 1234;
        appender.setMaxFlushTime(newValue);

        // Verify that the internal field was updated
        int actualValue = (int) maxFlushTimeField.get(appender);
        assertEquals("maxFlushTime should be updated to the value passed to setMaxFlushTime",
                     newValue, actualValue);
    }
}
