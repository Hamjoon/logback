package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferAppender#setMaxSize(int)}.
 */
public class CyclicBufferAppender_setMaxSize_8_SBTest {

    @Test
    public void testSetMaxSize() throws Exception {
        // Create the appender and start it so that the internal CyclicBuffer is created.
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        appender.start();

        // Verify the default maxSize (Logback's default is 128).
        int defaultSize = appender.getMaxSize();
        assertTrue("Default maxSize should be > 0", defaultSize > 0);

        // Change the maxSize to a smaller value.
        int newSize = 10;
        appender.setMaxSize(newSize);
        assertEquals("maxSize field should be updated", newSize, appender.getMaxSize());

        // Access the private CyclicBuffer field to verify it has been resized.
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> cb = (CyclicBuffer<Object>) cbField.get(appender);
        assertNotNull("CyclicBuffer should have been created", cb);
        assertEquals("CyclicBuffer should have the new maxSize", newSize, cb.getMaxSize());

        // Populate the buffer with more events than the new capacity and ensure it respects the limit.
        for (int i = 0; i < 15; i++) {
            appender.append(new MockLoggingEvent("msg-" + i));
        }
        // The buffer should contain at most 'newSize' events.
        assertEquals("Buffer should contain exactly the configured maxSize events", newSize, cb.length());

        // Verify that the oldest events have been discarded (the buffer should hold the last 'newSize' messages).
        for (int i = 0; i < newSize; i++) {
            Object obj = cb.get(i);
            assertTrue("Buffer element should be a MockLoggingEvent", obj instanceof MockLoggingEvent);
            MockLoggingEvent ev = (MockLoggingEvent) obj;
            assertEquals("msg-" + (15 - newSize + i), ev.getMessage());
        }
    }

    /**
     * Minimal concrete class used for testing. It only provides a {@code getMessage()}
     * method which the test asserts against.
     */
    private static class MockLoggingEvent {
        private final String message;

        MockLoggingEvent(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }
}
