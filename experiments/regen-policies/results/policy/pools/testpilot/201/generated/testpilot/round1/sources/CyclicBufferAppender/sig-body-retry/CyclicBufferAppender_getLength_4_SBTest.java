package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CyclicBufferAppender#getLength()}.
 */
public class CyclicBufferAppender_getLength_4_SBTest {

    @Test
    public void testGetLength() {
        // Create an appender that works with generic Object events.
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();

        // Configure a reasonable buffer size.
        appender.setMaxSize(5);

        // 1. When the appender has NOT been started, getLength() must return 0.
        assertEquals("Length should be 0 before start()", 0, appender.getLength());

        // 2. Start the appender – the internal CyclicBuffer is created but still empty.
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());
        assertEquals("Length should be 0 immediately after start()", 0, appender.getLength());

        // 3. Append a mock event and verify the length increments.
        Object mockEvent1 = Mockito.mock(Object.class);
        appender.doAppend(mockEvent1);
        assertEquals("Length should be 1 after one event", 1, appender.getLength());

        // 4. Append a second mock event.
        Object mockEvent2 = Mockito.mock(Object.class);
        appender.doAppend(mockEvent2);
        assertEquals("Length should be 2 after two events", 2, appender.getLength());

        // 5. Stop the appender – getLength() should still reflect the number of events already stored.
        appender.stop();
        assertFalse("Appender should be stopped", appender.isStarted());
        assertEquals("Length should remain 2 after stop()", 2, appender.getLength());
    }
}
