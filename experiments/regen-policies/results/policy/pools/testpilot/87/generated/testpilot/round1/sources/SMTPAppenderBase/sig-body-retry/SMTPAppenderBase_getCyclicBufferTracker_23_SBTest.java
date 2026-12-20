package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getCyclicBufferTracker_23_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and trigger the {@code start()} logic that creates the
     * {@link CyclicBufferTracker}.
     *
     * The implementation supplies the two abstract layout‑creation methods that
     * {@code SMTPAppenderBase} requires.  The returned {@link Layout} objects are
     * deliberately simple – they only need to satisfy the interface contract.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected Layout<String> makeSubjectLayout() {
            return new SimpleLayout();
        }

        @Override
        protected Layout<String> makeNewToPatternLayout(String toPattern) {
            // The pattern is irrelevant for this test – we just return a dummy layout.
            return new SimpleLayout();
        }

        /**
         * Helper layout implementation that satisfies all abstract methods of
         * {@link Layout}.  The content returned is not used by the test.
         */
        private static class SimpleLayout implements Layout<String> {

            @Override
            public String doLayout(String event) {
                return "subject";
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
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

            @Override
            public String getContentType() {
                // The content type is irrelevant for the test – any non‑null value works.
                return "text/plain";
            }
        }

        /**
         * The upstream {@code SMTPAppenderBase} class provides a public
         * {@code setBufferSize(int)} method, but older versions of Logback may
         * expose it only as a protected setter.  To keep the test compatible with
         * all supported versions we expose a public delegating method here.
         */
        public void setBufferSize(int size) {
            super.setBufferSize(size);
        }
    }

    @Test
    public void testGetCyclicBufferTracker() throws Exception {
        // Arrange: create the appender, configure a known buffer size and start it.
        TestSMTPAppender appender = new TestSMTPAppender();
        int expectedBufferSize = 7;
        appender.setBufferSize(expectedBufferSize);
        appender.start();

        // Act: retrieve the tracker via the method under test.
        CyclicBufferTracker<String> tracker = appender.getCyclicBufferTracker();

        // Assert: the tracker is non‑null and the same instance is returned on subsequent calls.
        assertNotNull("CyclicBufferTracker should be instantiated after start()", tracker);
        assertSame("Subsequent calls should return the same CyclicBufferTracker instance",
                tracker, appender.getCyclicBufferTracker());

        // Verify that the tracker was configured with the buffer size we set.
        // Some Logback versions expose the size via getMaxSize(), others only via a private field.
        int actualSize;
        try {
            // Preferred: use the public accessor if it exists.
            actualSize = (int) tracker.getClass()
                    .getMethod("getMaxSize")
                    .invoke(tracker);
        } catch (NoSuchMethodException e) {
            // Fallback: read the private 'maxSize' field via reflection.
            Field maxSizeField = tracker.getClass().getDeclaredField("maxSize");
            maxSizeField.setAccessible(true);
            actualSize = maxSizeField.getInt(tracker);
        }

        assertEquals("CyclicBufferTracker should be configured with the buffer size set on the appender",
                expectedBufferSize, actualSize);

        // Clean up.
        appender.stop();
    }
}
