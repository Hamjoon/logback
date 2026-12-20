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
        // Create an AsyncAppenderBase instance (use Object as the generic type)
        AsyncAppenderBase<Object> asyncAppender = new AsyncAppenderBase<>();

        // Set a specific max flush time
        int expectedFlushTime = 1234;
        asyncAppender.setMaxFlushTime(expectedFlushTime);

        // Use reflection to read the private field "maxFlushTime"
        Field maxFlushTimeField = AsyncAppenderBase.class.getDeclaredField("maxFlushTime");
        maxFlushTimeField.setAccessible(true);
        int actualFlushTime = (int) maxFlushTimeField.get(asyncAppender);

        // Verify that the field was updated correctly
        assertEquals("maxFlushTime should be set to the value passed to setMaxFlushTime",
                     expectedFlushTime, actualFlushTime);
    }
}
