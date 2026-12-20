package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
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
        CyclicBufferAppender<ILoggingEvent> appender = new CyclicBufferAppender<>();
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
        CyclicBuffer<ILoggingEvent> cb = (CyclicBuffer<ILoggingEvent>) cbField.get(appender);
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
            ILoggingEvent ev = cb.get(i);
            assertEquals("msg-" + (15 - newSize + i), ev.getMessage());
        }
    }

    /**
     * Minimal concrete implementation of {@link ILoggingEvent} used for testing.
     */
    private static class MockLoggingEvent implements ILoggingEvent {
        private final String message;

        MockLoggingEvent(String message) {
            this.message = message;
        }

        @Override public String getThreadName() { return null; }
        @Override public Level getLevel() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Object[] getArgumentArray() { return null; }
        @Override public String getFormattedMessage() { return message; }
        @Override public String getLoggerName() { return null; }
        @Override public LoggerContextVO getLoggerContextVO() { return null; }
        @Override public IThrowableProxy getThrowableProxy() { return null; }
        @Override public StackTraceElement[] getCallerData() { return new StackTraceElement[0]; }
        @Override public boolean hasCallerData() { return false; }
        @Override public Marker getMarker() { return null; }
        @Override public Map<String, String> getMDCPropertyMap() { return null; }
        @Override public Map<String, String> getMdc() { return null; }
        @Override public long getTimeStamp() { return 0; }
        @Override public void prepareForDeferredProcessing() {}
    }
}
