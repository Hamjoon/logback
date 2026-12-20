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
        // Create the appender and configure an initial size
        CyclicBufferAppender<ILoggingEvent> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(5);          // initial capacity
        appender.start();                // allocate the internal CyclicBuffer

        // Append five distinct mock events
        ILoggingEvent[] events = new ILoggingEvent[5];
        for (int i = 0; i < 5; i++) {
            events[i] = Mockito.mock(ILoggingEvent.class);
            // give each mock a distinct toString() value for easier debugging
            Mockito.when(events[i].toString()).thenReturn("event-" + i);
            appender.doAppend(events[i]);
        }

        // Verify that the buffer length matches the initial max size
        assertEquals("Buffer length should be 5 after appending five events", 5, appender.getLength());

        // Reduce the max size – the buffer should shrink and keep the most recent events
        appender.setMaxSize(3);

        // After resizing, the length must be the new max size
        assertEquals("Buffer length should be reduced to 3 after setMaxSize(3)", 3, appender.getLength());

        // The buffer should now contain the three most recent events: events[2], events[3], events[4]
        assertSame("First element after resize should be the third original event", events[2], appender.get(0));
        assertSame("Second element after resize should be the fourth original event", events[3], appender.get(1));
        assertSame("Third element after resize should be the fifth original event", events[4], appender.get(2));
    }
}
