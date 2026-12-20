package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Tests the behaviour of {@link CyclicBufferAppender#stop()}.
 * The method is expected to clear the internal cyclic buffer so that
 * subsequent calls to {@code getBuffer()} (via reflection) return {@code null}.
 */
public class CyclicBufferAppender_stop_2_STest {

    @Test
    public void testStop() throws Exception {
        // Create an appender for String events
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Provide a minimal context required by AppenderBase.start()
        appender.setContext(new ContextBase());

        // Use a small buffer size for easier verification
        appender.setMaxSize(4);

        // Start the appender – this creates the internal CyclicBuffer instance
        appender.start();
        assertTrue(appender.isStarted());

        // Append a single event
        String event = "test-event";
        appender.doAppend(event);

        // Access the private CyclicBuffer field (named "cb" in Logback 1.2.x)
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<String> cbBeforeStop = (CyclicBuffer<String>) cbField.get(appender);

        // Verify that the buffer exists and contains the appended event
        assertNotNull("CyclicBuffer should be created after start()", cbBeforeStop);
        assertEquals("CyclicBuffer should contain one element", 1, cbBeforeStop.length());
        assertEquals(event, cbBeforeStop.get(0));

        // Invoke stop() – this should clear the internal buffer reference
        appender.stop();
        assertFalse(appender.isStarted());

        // After stop, the internal buffer reference must be null
        CyclicBuffer<String> cbAfterStop = (CyclicBuffer<String>) cbField.get(appender);
        assertThat("CyclicBuffer should be cleared after stop()", cbAfterStop, nullValue());
    }
}
