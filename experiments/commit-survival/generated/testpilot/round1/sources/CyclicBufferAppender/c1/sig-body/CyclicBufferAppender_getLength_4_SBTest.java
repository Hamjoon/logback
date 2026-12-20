package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CyclicBufferAppender#getLength()}.
 */
public class CyclicBufferAppender_getLength_4_SBTest {

    @Test
    public void testGetLength() {
        // Create the appender (raw type is acceptable for the test)
        CyclicBufferAppender<DeferredProcessingAware> appender = new CyclicBufferAppender<>();

        // Configure a small buffer size to keep the test lightweight
        appender.setMaxSize(5);

        // Before the appender is started, getLength() must return 0
        assertThat("Length before start", appender.getLength(), Matchers.equalTo(0));

        // Start the appender – now it should delegate to the internal CyclicBuffer
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // After start but before any events, length is still 0
        assertThat("Length after start, no events", appender.getLength(), Matchers.equalTo(0));

        // Append a mock event and verify the length increments
        DeferredProcessingAware event1 = Mockito.mock(DeferredProcessingAware.class);
        appender.doAppend(event1);
        assertThat("Length after one event", appender.getLength(), Matchers.equalTo(1));

        // Append a second mock event
        DeferredProcessingAware event2 = Mockito.mock(DeferredProcessingAware.class);
        appender.doAppend(event2);
        assertThat("Length after two events", appender.getLength(), Matchers.equalTo(2));

        // Stop the appender and ensure length falls back to 0 (as per implementation)
        appender.stop();
        assertThat("Length after stop", appender.getLength(), Matchers.equalTo(0));
    }
}
