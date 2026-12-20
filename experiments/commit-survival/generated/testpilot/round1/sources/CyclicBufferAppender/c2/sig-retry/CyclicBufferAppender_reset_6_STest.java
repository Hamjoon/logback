package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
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
        // Arrange: create and start the appender
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        appender.setContext(new ContextBase());
        appender.start();

        // Verify it starts with an empty buffer
        assertThat(appender.getLength(), is(0));

        // Act: append a mock object (the actual type is irrelevant for the buffer)
        Object mockEvent = Mockito.mock(Object.class);
        appender.doAppend(mockEvent);

        // Assert: buffer now contains one event
        assertThat(appender.getLength(), is(1));

        // Act: reset the appender
        appender.reset();

        // Assert: buffer is cleared
        assertThat(appender.getLength(), is(0));

        // Act: append another event after reset
        Object secondMock = Mockito.mock(Object.class);
        appender.doAppend(secondMock);

        // Assert: buffer works again and contains exactly one event
        assertThat(appender.getLength(), is(1));
    }
}
