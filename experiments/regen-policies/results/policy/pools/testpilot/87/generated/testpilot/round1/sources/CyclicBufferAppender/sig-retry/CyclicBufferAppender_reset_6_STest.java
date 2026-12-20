package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CyclicBufferAppender#reset()}.
 */
public class CyclicBufferAppender_reset_6_STest {

    @Test
    public void testReset() {
        // Create the appender and configure a small buffer size
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(5);
        appender.start();

        // Mock a logging event – the content of the event is irrelevant for this test
        Object mockEvent = Mockito.mock(Object.class);

        // Append three events; the cyclic buffer should now contain three entries
        appender.doAppend(mockEvent);
        appender.doAppend(mockEvent);
        appender.doAppend(mockEvent);

        CyclicBuffer<Object> buffer = appender.getCyclicBuffer();
        assertEquals("Buffer should contain three events before reset", 3, buffer.length());

        // Invoke reset – the buffer must be cleared
        appender.reset();
        assertEquals("Buffer should be empty after reset", 0, buffer.length());

        // After reset the appender must still be functional; append another event
        appender.doAppend(mockEvent);
        assertEquals("Buffer should contain one event after appending post‑reset", 1, buffer.length());

        // Clean up
        appender.stop();
    }
}
