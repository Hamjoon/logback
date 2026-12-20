package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#setNeverBlock(boolean)}.
 */
public class AsyncAppenderBase_setNeverBlock_14_STest {

    @Test
    public void testSetNeverBlock() throws Exception {
        // Create a concrete AsyncAppenderBase instance (type parameter can be any Object)
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<>();

        // Use a tiny queue so we can start the appender without heavy resources
        appender.setQueueSize(1);
        // Initialise the flag to false
        appender.setNeverBlock(false);
        // Start the appender (required before the flag is consulted)
        appender.start();

        // Access the private 'neverBlock' field via reflection
        Field neverBlockField = AsyncAppenderBase.class.getDeclaredField("neverBlock");
        neverBlockField.setAccessible(true);

        // Verify that the flag is initially false
        assertEquals(Boolean.FALSE, neverBlockField.get(appender));

        // Change the flag to true
        appender.setNeverBlock(true);

        // Verify that the flag has been updated
        assertEquals(Boolean.TRUE, neverBlockField.get(appender));

        // Clean up
        appender.stop();
    }
}
