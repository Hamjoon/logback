package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CyclicBufferAppender#stop()}.
 */
public class CyclicBufferAppender_stop_2_STest {

    @Test
    public void testStop() {
        // Arrange: create appender, set a mock context and start it
        CyclicBufferAppender<DeferredProcessingAware> appender = new CyclicBufferAppender<>();
        Context mockContext = Mockito.mock(Context.class);
        appender.setContext(mockContext);
        appender.start();

        // Verify that the appender is started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Append a mock logging event (any DeferredProcessingAware instance)
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);
        appender.append(mockEvent);

        // Ensure the event was stored in the cyclic buffer
        assertEquals("Buffer should contain one event after append", 1, appender.getLength());

        // Act: stop the appender
        appender.stop();

        // Assert: the appender is no longer started
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // The internal cyclic buffer should be cleared (length = 0)
        assertEquals("Buffer should be cleared after stop()", 0, appender.getLength());
    }
}
