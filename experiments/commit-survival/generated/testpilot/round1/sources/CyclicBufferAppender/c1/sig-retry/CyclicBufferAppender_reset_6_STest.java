package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CyclicBufferAppender#reset()}.
 */
public class CyclicBufferAppender_reset_6_STest {

    @Test
    public void testReset() {
        // Create the appender and start it (required before appending)
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        appender.start();

        // Append a simple object as a mock event
        Object mockEvent = new Object();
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
        Object secondMock = new Object();
        appender.doAppend(secondMock);
        assertThat("Buffer should contain one event after appending post‑reset", appender.getLength(),
                Matchers.is(1));
    }
}
