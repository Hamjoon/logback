package ch.qos.logback.core.read;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CyclicBufferAppender#getLength()}.
 */
public class CyclicBufferAppender_getLength_4_STest {

    @Test
    public void testGetLength() {
        // Create and configure the appender
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        appender.setContext(new ContextBase());
        appender.setMaxSize(3);          // small buffer to test overflow handling
        appender.start();

        // Mock a logging event – the content is irrelevant for length calculation
        Object mockEvent = Mockito.mock(Object.class);

        // Append two events and verify length is 2
        appender.doAppend(mockEvent);
        appender.doAppend(mockEvent);
        assertEquals("Length after two appends should be 2", 2, appender.getLength());

        // Append two more events (total 4) – buffer size is 3, so length should cap at 3
        appender.doAppend(mockEvent);
        appender.doAppend(mockEvent);
        assertEquals("Length after exceeding maxSize should be capped at 3", 3, appender.getLength());

        // Clean up
        appender.stop();
    }
}
