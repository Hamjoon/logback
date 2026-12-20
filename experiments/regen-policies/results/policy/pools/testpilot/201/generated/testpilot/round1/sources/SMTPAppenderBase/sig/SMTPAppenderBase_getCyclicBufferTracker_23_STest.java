package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getCyclicBufferTracker_23_STest {

    /**
     * Verify that {@link SMTPAppenderBase#getCyclicBufferTracker()} lazily creates a
     * {@link CyclicBufferTracker}, returns the same instance on subsequent calls and
     * respects the {@code bufferSize} property.
     */
    @Test
    public void testGetCyclicBufferTracker() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        TestSMTPAppender appender = new TestSMTPAppender();

        // Configure a small buffer size to make the test deterministic
        int expectedSize = 3;
        appender.setBufferSize(expectedSize);

        // First call – should create a new tracker
        CyclicBufferTracker<Object> tracker1 = appender.getCyclicBufferTracker();
        assertNotNull("Tracker should not be null after first call", tracker1);

        // Second call – should return the same tracker instance
        CyclicBufferTracker<Object> tracker2 = appender.getCyclicBufferTracker();
        assertSame("Subsequent calls must return the same tracker instance", tracker1, tracker2);

        // The underlying CyclicBuffer must have the size we configured
        CyclicBuffer<Object> buffer = tracker1.getCyclicBuffer();
        assertNotNull("CyclicBuffer inside the tracker must not be null", buffer);
        assertEquals("CyclicBuffer max size must match the configured bufferSize",
                expectedSize, buffer.getMaxSize());
    }

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}.
     * Only the abstract {@code getSubjectStr} method is implemented – the rest of the
     * behaviour is inherited from {@link ch.qos.logback.core.AppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String getSubjectStr(Object event) {
            // Simple deterministic subject – not used in this test
            return "test-subject";
        }
    }
}
