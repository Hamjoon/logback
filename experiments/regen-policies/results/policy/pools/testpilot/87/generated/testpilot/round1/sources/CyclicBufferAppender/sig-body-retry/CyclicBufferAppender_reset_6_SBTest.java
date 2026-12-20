package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CyclicBufferAppender#reset()}.
 */
public class CyclicBufferAppender_reset_6_SBTest {

    @Test
    public void testReset() {
        // Arrange: create the appender, configure a small buffer and start it
        CyclicBufferAppender<DeferredProcessingAware> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(5);          // small size makes the test deterministic
        appender.start();

        // Act: append a few mock logging events
        DeferredProcessingAware ev1 = Mockito.mock(DeferredProcessingAware.class);
        DeferredProcessingAware ev2 = Mockito.mock(DeferredProcessingAware.class);
        appender.doAppend(ev1);
        appender.doAppend(ev2);

        // Verify that the buffer contains the events
        assertEquals("Buffer should contain 2 events before reset", 2, appender.getLength());

        // Act: reset the appender
        appender.reset();

        // Assert: the buffer is cleared
        assertEquals("Buffer should be empty after reset", 0, appender.getLength());

        // Additional sanity check: appender should still accept new events after reset
        DeferredProcessingAware ev3 = Mockito.mock(DeferredProcessingAware.class);
        appender.doAppend(ev3);
        assertEquals("Buffer should contain 1 event after appending post‑reset", 1, appender.getLength());
    }
}
