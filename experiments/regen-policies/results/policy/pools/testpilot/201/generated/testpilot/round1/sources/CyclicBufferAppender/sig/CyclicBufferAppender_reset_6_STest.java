package ch.qos.logback.core.read;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CyclicBufferAppender#reset()}.
 */
public class CyclicBufferAppender_reset_6_STest {

    @Test
    public void testReset() {
        // Arrange: create the appender and start it
        CyclicBufferAppender<ILoggingEvent> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(10);          // ensure a reasonable buffer size
        appender.start();

        // Act: append a few mock logging events
        ILoggingEvent ev1 = Mockito.mock(ILoggingEvent.class);
        ILoggingEvent ev2 = Mockito.mock(ILoggingEvent.class);
        appender.doAppend(ev1);
        appender.doAppend(ev2);

        // Verify that the buffer contains the events
        assertThat("buffer should contain 2 events before reset", appender.getLength(), is(2));

        // Act: reset the appender
        appender.reset();

        // Assert: the buffer must be empty after reset
        assertThat("buffer should be empty after reset", appender.getLength(), is(0));

        // Also verify that the appender is still started (reset should not stop it)
        assertTrue("appender should remain started after reset", appender.isStarted());

        // Clean up
        appender.stop();
    }
}
