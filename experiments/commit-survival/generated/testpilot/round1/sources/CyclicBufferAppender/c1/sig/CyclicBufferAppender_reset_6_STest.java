package ch.qos.logback.core.read;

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
public class CyclicBufferAppender_reset_6_STest {

    @Test
    public void testReset() {
        // Create the appender and start it (required before appending)
        CyclicBufferAppender<ILoggingEvent> appender = new CyclicBufferAppender<>();
        appender.start();

        // Append a mock logging event
        ILoggingEvent mockEvent = Mockito.mock(ILoggingEvent.class);
        appender.doAppend(mockEvent);

        // Verify that the buffer now contains one event
        assertThat("Buffer should contain one event before reset", appender.getLength(),
                Matchers.is(1));

        // Call reset()
        appender.reset();

        // After reset the buffer must be empty
        assertThat("Buffer should be empty after reset", appender.getLength(),
                Matchers.is(0));

        // Also verify that subsequent appends work as expected
        ILoggingEvent secondMock = Mockito.mock(ILoggingEvent.class);
        appender.doAppend(secondMock);
        assertThat("Buffer should contain one event after appending post‑reset", appender.getLength(),
                Matchers.is(1));
    }
}
