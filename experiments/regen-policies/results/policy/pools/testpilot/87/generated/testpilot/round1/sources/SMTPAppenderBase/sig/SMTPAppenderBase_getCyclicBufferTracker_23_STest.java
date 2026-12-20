package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getCyclicBufferTracker_23_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getCyclicBufferTracker()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Very simple layout – it is never used in this test.
            return new Layout<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "";
                }

                @Override
                public void start() {
                }

                @Override
                public void stop() {
                }

                @Override
                public boolean isStarted() {
                    return true;
                }
            };
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are not testing the actual appending logic.
        }
    }

    @Test
    public void testGetCyclicBufferTracker() {
        // Create the concrete appender and configure a small buffer size
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setBufferSize(7);   // any positive number works

        // First call should create a non‑null tracker
        CyclicBufferTracker<Object> tracker1 = appender.getCyclicBufferTracker();
        assertNotNull("The first call to getCyclicBufferTracker() must not return null", tracker1);

        // Subsequent calls must return the same instance (lazy‑initialised singleton)
        CyclicBufferTracker<Object> tracker2 = appender.getCyclicBufferTracker();
        assertSame("Subsequent calls must return the same CyclicBufferTracker instance", tracker1, tracker2);

        // The underlying CyclicBuffer must be instantiated and honour the configured size
        CyclicBuffer<Object> buffer = tracker1.getCyclicBuffer();
        assertNotNull("The CyclicBuffer inside the tracker must not be null", buffer);
        assertEquals("The CyclicBuffer should have the size that was configured on the appender",
                7, buffer.getMaxSize());
    }
}
