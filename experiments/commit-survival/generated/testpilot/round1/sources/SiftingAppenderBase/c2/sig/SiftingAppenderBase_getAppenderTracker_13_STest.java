package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and invoke the protected {@code getAppenderTracker()} method.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // Return a simple no‑op appender for the purpose of the test.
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
        TestSiftingAppender appender = new TestSiftingAppender();

        // First call should create a non‑null tracker.
        SiftingAppenderBase.AppenderTracker<String> tracker1 = appender.getAppenderTracker();
        assertNotNull("The first call to getAppenderTracker() must not return null", tracker1);

        // Subsequent calls must return the same instance (lazy‑initialisation semantics).
        SiftingAppenderBase.AppenderTracker<String> tracker2 = appender.getAppenderTracker();
        assertSame("Subsequent calls to getAppenderTracker() must return the same instance",
                tracker1, tracker2);

        // The tracker should be an instance of the expected inner class.
        assertTrue("Tracker should be an instance of SiftingAppenderBase.AppenderTracker",
                tracker1 instanceof SiftingAppenderBase.AppenderTracker);
    }
}
