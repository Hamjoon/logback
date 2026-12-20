package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CyclicBufferAppender#setMaxSize(int)}.
 */
public class CyclicBufferAppender_setMaxSize_8_STest {

    @Test
    public void testSetMaxSize() {
        // Create the appender and configure an initial max size
        CyclicBufferAppender<ILoggingEvent> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(3);
        appender.start();

        // Helper to create distinct mock events
        ILoggingEvent event(int id) {
            ILoggingEvent e = Mockito.mock(ILoggingEvent.class);
            Mockito.when(e.getMessage()).thenReturn("event-" + id);
            return e;
        }

        // Append five events – only the last three should be kept (maxSize = 3)
        for (int i = 1; i <= 5; i++) {
            appender.doAppend(event(i));
        }
        CyclicBuffer<ILoggingEvent> buffer = appender.getCyclicBuffer();
        assertEquals("Buffer should contain exactly 3 events after initial overflow", 3, buffer.length());

        // Verify that the retained events are the last three (3,4,5)
        assertEquals("event-3", buffer.get(0).getMessage());
        assertEquals("event-4", buffer.get(1).getMessage());
        assertEquals("event-5", buffer.get(2).getMessage());

        // Increase the max size to 5 – the existing three events must stay
        appender.setMaxSize(5);
        assertEquals("Buffer max size should be updated to 5", 5, buffer.getMaxSize());

        // Append two more events; now the buffer should hold five events
        appender.doAppend(event(6));
        appender.doAppend(event(7));
        assertEquals("Buffer should contain 5 events after growing and adding two more", 5, buffer.length());
        assertEquals("event-3", buffer.get(0).getMessage());
        assertEquals("event-4", buffer.get(1).getMessage());
        assertEquals("event-5", buffer.get(2).getMessage());
        assertEquals("event-6", buffer.get(3).getMessage());
        assertEquals("event-7", buffer.get(4).getMessage());

        // Decrease the max size to 2 – the buffer must be truncated to the most recent two events
        appender.setMaxSize(2);
        assertEquals("Buffer max size should be updated to 2", 2, buffer.getMaxSize());
        assertEquals("Buffer should be truncated to 2 events", 2, buffer.length());
        // After truncation the retained events are the two most recent: 6 and 7
        assertEquals("event-6", buffer.get(0).getMessage());
        assertEquals("event-7", buffer.get(1).getMessage());

        // Clean up
        appender.stop();
    }

    // Local helper method to keep the test concise
    private ILoggingEvent event(int id) {
        ILoggingEvent e = Mockito.mock(ILoggingEvent.class);
        Mockito.when(e.getMessage()).thenReturn("event-" + id);
        return e;
    }
}
