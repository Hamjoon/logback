package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CyclicBufferAppender#reset()}.
 */
public class CyclicBufferAppender_reset_6_SBTest {

    @Test
    public void testReset() {
        // Arrange: create an appender with a small buffer, start it and add a single event.
        CyclicBufferAppender<ILoggingEvent> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(5);               // small buffer for the test
        appender.start();                     // initialise the internal CyclicBuffer

        ILoggingEvent mockEvent = Mockito.mock(ILoggingEvent.class);
        appender.doAppend(mockEvent);         // add one event to the buffer

        // Pre‑condition: the buffer should contain exactly one event.
        assertEquals("Buffer should contain one event before reset", 1, appender.getLength());

        // Act: invoke the method under test.
        appender.reset();

        // Assert: the buffer must be cleared – length should be zero.
        assertEquals("Buffer should be empty after reset", 0, appender.getLength());
    }
}
