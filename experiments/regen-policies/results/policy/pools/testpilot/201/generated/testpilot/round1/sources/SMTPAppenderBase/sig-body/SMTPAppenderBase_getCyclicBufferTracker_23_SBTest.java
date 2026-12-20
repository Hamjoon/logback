package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getCyclicBufferTracker_23_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and trigger the {@code start()} logic that creates the
     * {@link CyclicBufferTracker}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }
    }

    @Test
    public void testGetCyclicBufferTracker() {
        // Arrange: create the appender, configure a small buffer size and start it
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setBufferSize(7);          // any positive value
        appender.start();                  // initialises the internal CyclicBufferTracker

        // Act: retrieve the tracker twice
        CyclicBufferTracker<Object> trackerFirst = appender.getCyclicBufferTracker();
        CyclicBufferTracker<Object> trackerSecond = appender.getCyclicBufferTracker();

        // Assert: the tracker is created, not null, and the same instance is returned each call
        assertNotNull("CyclicBufferTracker should be instantiated after start()", trackerFirst);
        assertSame("Subsequent calls must return the same CyclicBufferTracker instance",
                trackerFirst, trackerSecond);
    }
}
