package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferAppender#stop()}.
 */
public class CyclicBufferAppender_stop_2_STest {

    @Test
    public void testStop() throws Exception {
        // Create the appender and configure a small buffer size.
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(3);

        // Start the appender so that it can accept events.
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // Append a simple event.
        String event = "test-event";
        appender.doAppend(event);

        // Access the private CyclicBuffer field to verify that an event was stored.
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> cb = (CyclicBuffer<Object>) cbField.get(appender);
        assertThat("Buffer should contain at least one event before stop()", cb.length(),
                Matchers.greaterThan(0));

        // Invoke stop().
        appender.stop();

        // After stop the appender must report not started.
        assertFalse("Appender should be stopped", appender.isStarted());

        // The buffer must be cleared.
        assertEquals("Buffer should be empty after stop()", 0, cb.length());
    }
}
