package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getCyclicBufferTracker_23_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that satisfies
     * the abstract contract of the current Logback version.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        /**
         * New abstract method introduced in recent Logback releases.
         * For the purpose of this test we can safely return {@code null}
         * because the layout is never used.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testGetCyclicBufferTracker() {
        // Arrange: create the appender
        TestSMTPAppender appender = new TestSMTPAppender();

        // Some Logback versions expose a public setter for the buffer size.
        // If it exists we set a known value; otherwise we ignore the exception.
        try {
            appender.getClass()
                    .getMethod("setBufferSize", int.class)
                    .invoke(appender, 10);
        } catch (Exception ignored) {
            // No‑op – the test does not depend on the buffer size being set.
        }

        // Act: obtain the tracker twice
        CyclicBufferTracker<Object> tracker1 = appender.getCyclicBufferTracker();
        CyclicBufferTracker<Object> tracker2 = appender.getCyclicBufferTracker();

        // Assert: the tracker is created and cached
        assertNotNull("Tracker should not be null", tracker1);
        assertSame("Subsequent calls must return the same CyclicBufferTracker instance",
                tracker1, tracker2);
    }
}
