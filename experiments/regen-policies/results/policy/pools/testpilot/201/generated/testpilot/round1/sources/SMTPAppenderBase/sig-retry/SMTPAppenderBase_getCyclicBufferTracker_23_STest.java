package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getCyclicBufferTracker_23_STest {

    /**
     * Verify that {@link SMTPAppenderBase#getCyclicBufferTracker()} lazily creates a
     * {@link CyclicBufferTracker}, returns the same instance on subsequent calls and
     * respects the {@code bufferSize} property.
     */
    @Test
    public void testGetCyclicBufferTracker() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase
        TestSMTPAppender appender = new TestSMTPAppender();

        // Configure a small buffer size to make the test deterministic.
        // Use reflection to avoid compile‑time dependency on a possibly missing setter.
        int expectedSize = 3;
        Field bufferSizeField = SMTPAppenderBase.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        bufferSizeField.setInt(appender, expectedSize);

        // First call – should create a new tracker
        CyclicBufferTracker<Object> tracker1 = appender.getCyclicBufferTracker();
        assertNotNull("Tracker should not be null after first call", tracker1);

        // Second call – should return the same tracker instance
        CyclicBufferTracker<Object> tracker2 = appender.getCyclicBufferTracker();
        assertSame("Subsequent calls must return the same tracker instance", tracker1, tracker2);

        // The underlying CyclicBuffer must have the size we configured.
        // Access it via reflection to stay independent of the method's visibility.
        Method getCyclicBufferMethod = tracker1.getClass().getMethod("getCyclicBuffer");
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> buffer = (CyclicBuffer<Object>) getCyclicBufferMethod.invoke(tracker1);
        assertNotNull("CyclicBuffer inside the tracker must not be null", buffer);

        Method getMaxSizeMethod = buffer.getClass().getMethod("getMaxSize");
        int actualSize = (int) getMaxSizeMethod.invoke(buffer);
        assertEquals("CyclicBuffer max size must match the configured bufferSize",
                expectedSize, actualSize);
    }

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}.
     * Only the abstract {@code getSubjectStr} and {@code makeNewToPatternLayout}
     * methods are implemented – the rest of the behaviour is inherited from
     * {@link ch.qos.logback.core.AppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String getSubjectStr(Object event) {
            // Simple deterministic subject – not used in this test
            return "test-subject";
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Very small, deterministic layout implementation sufficient for the test.
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            layout.start();
            return layout;
        }
    }
}
