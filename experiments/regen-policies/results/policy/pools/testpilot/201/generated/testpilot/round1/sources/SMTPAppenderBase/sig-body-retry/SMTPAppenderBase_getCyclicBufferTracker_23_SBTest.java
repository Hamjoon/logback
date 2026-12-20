package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.Layout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getCyclicBufferTracker_23_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and trigger the {@code start()} logic that creates the
     * {@link CyclicBufferTracker}.
     *
     * The abstract method {@code makeNewToPatternLayout(String)} is implemented
     * with a stub that returns {@code null} because the layout is not required
     * for this particular test. A public wrapper for {@code setBufferSize(int)}
     * is also provided because the original method is {@code protected} in the
     * base class.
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

        /**
         * Stub implementation – the layout is irrelevant for the test.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        /**
         * Expose the protected {@code setBufferSize} method so the test can
         * configure the buffer size.
         */
        public void setBufferSizePublic(int size) {
            super.setBufferSize(size);
        }
    }

    @Test
    public void testGetCyclicBufferTracker() {
        // Arrange: create the appender, configure a small buffer size and start it
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setBufferSizePublic(7); // any positive value
        appender.start();                // initialises the internal CyclicBufferTracker

        // Act: retrieve the tracker twice
        CyclicBufferTracker<Object> trackerFirst = appender.getCyclicBufferTracker();
        CyclicBufferTracker<Object> trackerSecond = appender.getCyclicBufferTracker();

        // Assert: the tracker is created, not null, and the same instance is returned each call
        assertNotNull("CyclicBufferTracker should be instantiated after start()", trackerFirst);
        assertSame("Subsequent calls must return the same CyclicBufferTracker instance",
                trackerFirst, trackerSecond);
    }
}
