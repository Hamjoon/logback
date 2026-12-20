package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferAppender#setMaxSize(int)}.
 */
public class CyclicBufferAppender_setMaxSize_8_STest {

    @Test
    public void testSetMaxSize() throws Exception {
        // Create and start the appender (default maxSize = 128)
        CyclicBufferAppender<ILoggingEvent> appender = new CyclicBufferAppender<>();
        appender.setName("test");
        appender.start();

        // Helper to fetch the private fields via reflection
        Field bufferField = CyclicBufferAppender.class.getDeclaredField("cyclicBuffer");
        bufferField.setAccessible(true);
        Field maxSizeField = CyclicBufferAppender.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);

        // Append 10 mock events
        ILoggingEvent mockEvent = Mockito.mock(ILoggingEvent.class);
        for (int i = 0; i < 10; i++) {
            appender.doAppend(mockEvent);
        }

        // Verify that the buffer contains the 10 events
        @SuppressWarnings("unchecked")
        CyclicBuffer<ILoggingEvent> buffer = (CyclicBuffer<ILoggingEvent>) bufferField.get(appender);
        assertEquals("Buffer should contain 10 events after appends", 10, buffer.length());

        // Reduce the max size to 5 and verify truncation
        appender.setMaxSize(5);
        assertEquals("maxSize field should be updated to 5", 5, maxSizeField.getInt(appender));
        assertEquals("Buffer should be truncated to 5 events after reducing maxSize", 5, buffer.length());

        // Increase the max size to 20 and verify that new events can be added up to the new limit
        appender.setMaxSize(20);
        assertEquals("maxSize field should be updated to 20", 20, maxSizeField.getInt(appender));

        // Append 12 more events (total expected = 5 existing + 12 = 17, still below new maxSize)
        for (int i = 0; i < 12; i++) {
            appender.doAppend(mockEvent);
        }
        assertEquals("Buffer should contain 17 events after expanding maxSize and adding more", 17, buffer.length());

        // Finally, set maxSize to a value smaller than current length to ensure another truncation
        appender.setMaxSize(8);
        assertEquals("maxSize field should be updated to 8", 8, maxSizeField.getInt(appender));
        assertEquals("Buffer should be truncated to 8 events after second reduction", 8, buffer.length());

        // Clean up
        appender.stop();
    }
}
