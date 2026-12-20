package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code append(E)} method of {@link CyclicBufferAppender}.
 */
public class CyclicBufferAppender_append_3_STest {

    /**
     * A concrete subclass that exposes the protected {@code append} method.
     */
    private static class TestAppender extends CyclicBufferAppender<String> {
        void callAppend(String event) {
            super.append(event);
        }
    }

    @Test
    public void testAppend() throws Exception {
        // Arrange: create and start the appender with a small buffer size.
        TestAppender appender = new TestAppender();
        appender.setMaxSize(3);          // small size is enough for the test
        appender.start();                // initialises the internal CyclicBuffer

        // Act: append a single event.
        String expectedEvent = "sample-event";
        appender.callAppend(expectedEvent);

        // Assert: the internal CyclicBuffer should contain exactly that event.
        // The buffer field is named "cb" in Logback's CyclicBufferAppender.
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<String> cb = (CyclicBuffer<String>) cbField.get(appender);

        assertNotNull("CyclicBuffer should have been initialised", cb);
        assertEquals("Buffer should contain exactly one element", 1, cb.length());
        assertEquals("The stored event should match the appended one", expectedEvent, cb.get(0));
    }
}
