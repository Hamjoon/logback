package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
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
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected EventEvaluator<Object> makeEvaluator() {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testGetCyclicBufferTracker() {
        // Arrange: create the appender and configure a known buffer size
        TestSMTPAppender appender = new TestSMTPAppender();
        int expectedBufferSize = 10;
        appender.setBufferSize(expectedBufferSize);

        // Act: obtain the tracker twice
        CyclicBufferTracker<Object> tracker1 = appender.getCyclicBufferTracker();
        CyclicBufferTracker<Object> tracker2 = appender.getCyclicBufferTracker();

        // Assert: the tracker is created, has the correct max size, and is cached
        assertNotNull("Tracker should not be null", tracker1);
        assertEquals("Tracker max size should reflect the configured buffer size",
                expectedBufferSize, tracker1.getMaxSize());
        assertEquals("Tracker should initially be empty", 0, tracker1.getLength());

        // The same instance must be returned on subsequent calls
        assertSame("Subsequent calls must return the same CyclicBufferTracker instance",
                tracker1, tracker2);
    }
}
