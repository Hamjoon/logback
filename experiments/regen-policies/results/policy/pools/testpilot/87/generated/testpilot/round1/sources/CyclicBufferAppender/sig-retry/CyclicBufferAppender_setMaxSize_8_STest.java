package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link CyclicBufferAppender#setMaxSize(int)}.
 *
 * The original test used {@code ILoggingEvent} which is part of the
 * {@code logback-classic} module and is not available in the core module
 * used for these exercises.  To keep the test self‑contained we use
 * {@code String} as the event type – any object works because
 * {@link CyclicBufferAppender} only stores the references.
 */
public class CyclicBufferAppender_setMaxSize_8_STest {

    @Test
    public void testSetMaxSize() {
        // Create the appender and configure an initial size
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(5);          // initial capacity
        appender.start();                // allocate the internal CyclicBuffer

        // Append five distinct events (simple strings)
        String[] events = new String[5];
        for (int i = 0; i < 5; i++) {
            events[i] = "event-" + i;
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
