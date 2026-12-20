package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_STest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} that
     * supplies the required abstract methods and exposes the protected
     * {@code getAppenderTracker()} method for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // Simple no‑op appender – sufficient for the test.
            return new AppenderBase<String>() {
                @Override
                protected void append(String eventObject) {
                    // no‑op
                }
            };
        }

        /**
         * Newer Logback versions declare this method abstract. For the purpose
         * of the test we can safely return {@code false} – the method is only
         * used to decide whether an appender should be removed when the
         * discriminating value is no longer in use.
         */
        @Override
        protected boolean eventMarksEndOfLife(String discriminatingValue) {
            return false;
        }

        /**
         * Public wrapper that forwards to the protected {@code getAppenderTracker()}
         * method of the superclass. The return type is {@code Object} because the
         * concrete {@code AppenderTracker} class is package‑private in Logback.
         */
        public Object getTracker() {
            return super.getAppenderTracker();
        }
    }

    @Test
    public void testGetAppenderTracker() {
        TestSiftingAppender appender = new TestSiftingAppender();

        // First call should create a non‑null tracker.
        Object tracker1 = appender.getTracker();
        assertNotNull("The first call to getAppenderTracker() must not return null", tracker1);

        // Subsequent calls must return the same instance (lazy‑initialisation semantics).
        Object tracker2 = appender.getTracker();
        assertSame("Subsequent calls to getAppenderTracker() must return the same instance",
                tracker1, tracker2);
    }
}
