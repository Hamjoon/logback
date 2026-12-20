package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getCyclicBufferTracker_23_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and trigger the {@code start()} logic that creates the
     * {@link CyclicBufferTracker}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected Layout<String> makeSubjectLayout() {
            // A very simple Layout implementation – the content is irrelevant for this test.
            return new Layout<String>() {
                @Override
                public String doLayout(String event) {
                    return "subject";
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

                @Override
                public String getFileHeader() {
                    return null;
                }

                @Override
                public String getPresentationHeader() {
                    return null;
                }

                @Override
                public String getPresentationFooter() {
                    return null;
                }

                @Override
                public String getFileFooter() {
                    return null;
                }
            };
        }
    }

    @Test
    public void testGetCyclicBufferTracker() {
        // Arrange: create the appender, configure a known buffer size and start it.
        TestSMTPAppender appender = new TestSMTPAppender();
        int expectedBufferSize = 7;
        appender.setBufferSize(expectedBufferSize);
        appender.start();

        // Act: retrieve the tracker via the method under test.
        CyclicBufferTracker<String> tracker = appender.getCyclicBufferTracker();

        // Assert: the tracker is non‑null, the same instance is returned on subsequent calls,
        // and its configured maximum size matches the buffer size we set.
        assertNotNull("CyclicBufferTracker should be instantiated after start()", tracker);
        assertSame("Subsequent calls should return the same CyclicBufferTracker instance",
                tracker, appender.getCyclicBufferTracker());
        assertEquals("CyclicBufferTracker should be configured with the buffer size set on the appender",
                expectedBufferSize, tracker.getMaxSize());

        // Clean up.
        appender.stop();
    }
}
