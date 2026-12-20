package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import static org.junit.Assert.*;

public class CyclicBufferAppender_append_3_STest {

    /**
     * A concrete subclass that exposes the protected {@code append} method
     * and the underlying {@code CyclicBuffer} for verification.
     */
    private static class TestAppender extends CyclicBufferAppender<String> {

        /** expose protected append */
        public void callAppend(String event) {
            super.append(event);
        }

        /** expose the internal buffer via reflection (the field is package‑private) */
        public CyclicBuffer<String> getBuffer() {
            try {
                java.lang.reflect.Field f = CyclicBufferAppender.class.getDeclaredField("cyclicBuffer");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                CyclicBuffer<String> buf = (CyclicBuffer<String>) f.get(this);
                return buf;
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException("Unable to access cyclicBuffer field", e);
            }
        }
    }

    @Test
    public void testAppend() {
        // Arrange: create appender with a small buffer size and start it
        TestAppender appender = new TestAppender();
        appender.setMaxSize(3);   // small size makes the test deterministic
        appender.start();        // initialises the internal CyclicBuffer

        // Act: append a single event
        String event = "test-event";
        appender.callAppend(event);

        // Assert: the buffer should contain exactly one element, the event we added
        CyclicBuffer<String> buffer = appender.getBuffer();
        assertNotNull("CyclicBuffer should have been initialised", buffer);
        assertEquals("Buffer length after one append", 1, buffer.getLength());
        assertEquals("Stored event should match the appended one", event, buffer.get(0));

        // Clean‑up
        appender.stop();
    }
}
