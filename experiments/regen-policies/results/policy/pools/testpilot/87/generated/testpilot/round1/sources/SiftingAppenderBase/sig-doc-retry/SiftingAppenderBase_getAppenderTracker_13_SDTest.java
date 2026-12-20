package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_SDTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and exercise {@code getAppenderTracker()}.
     */
    private static class MySiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // Return a no‑op appender; the concrete behaviour is irrelevant for this test.
            return new AppenderBase<String>() {
                @Override
                protected void append(String eventObject) {
                    // no‑op
                }
            };
        }

        /**
         * Newer versions of {@link SiftingAppenderBase} require this method to be
         * implemented. For the purpose of this test we simply return {@code false}.
         */
        @Override
        protected boolean eventMarksEndOfLife(String discriminatingValue) {
            return false;
        }

        /**
         * Expose the protected {@code getAppenderTracker()} method for the test.
         */
        public Object getTracker() {
            return super.getAppenderTracker();
        }
    }

    @Test
    public void testGetAppenderTracker() {
        MySiftingAppender appender = new MySiftingAppender();

        // The tracker should be created lazily but must never be null.
        Object tracker1 = appender.getTracker();
        assertNotNull("Tracker must not be null before start()", tracker1);

        // Subsequent calls must return the same instance.
        Object tracker2 = appender.getTracker();
        assertSame("Subsequent calls must return the same tracker instance", tracker1, tracker2);

        // Starting the appender must not replace the tracker.
        appender.start();
        Object tracker3 = appender.getTracker();
        assertSame("Tracker must remain the same after start()", tracker1, tracker3);

        // The concrete type of the tracker must be the inner class defined in SiftingAppenderBase.
        // Since the inner class is not public we check its name contains "AppenderTracker".
        assertTrue("Tracker should be an instance of SiftingAppenderBase.AppenderTracker",
                tracker1.getClass().getName().contains("AppenderTracker"));
    }
}
