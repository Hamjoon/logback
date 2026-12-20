package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.SiftingAppenderBase.AppenderTracker;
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
    }

    @Test
    public void testGetAppenderTracker() {
        MySiftingAppender appender = new MySiftingAppender();

        // The tracker should be created lazily but must never be null.
        AppenderTracker<String> tracker1 = appender.getAppenderTracker();
        assertNotNull("Tracker must not be null before start()", tracker1);

        // Subsequent calls must return the same instance.
        AppenderTracker<String> tracker2 = appender.getAppenderTracker();
        assertSame("Subsequent calls must return the same tracker instance", tracker1, tracker2);

        // Starting the appender must not replace the tracker.
        appender.start();
        AppenderTracker<String> tracker3 = appender.getAppenderTracker();
        assertSame("Tracker must remain the same after start()", tracker1, tracker3);

        // The concrete type of the tracker must be the inner class defined in SiftingAppenderBase.
        assertTrue("Tracker should be an instance of SiftingAppenderBase.AppenderTracker",
                tracker1 instanceof SiftingAppenderBase.AppenderTracker);
    }
}
