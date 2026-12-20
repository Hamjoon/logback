package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link SiftingAppenderBase#getAppenderTracker()}.
 */
public class SiftingAppenderBase_getAppenderTracker_13_STest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and invoke {@code getAppenderTracker()}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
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
        TestSiftingAppender appender = new TestSiftingAppender();

        // First call should create a non‑null tracker.
        SiftingAppenderBase.AppenderTracker<String> tracker1 = appender.getAppenderTracker();
        assertNotNull("Tracker should not be null on first call", tracker1);

        // The tracker should initially contain no appenders.
        assertThat("Tracker should be empty initially", tracker1.getAllAppenders(), Matchers.empty());

        // Subsequent calls must return the same instance (lazy‑initialised singleton).
        SiftingAppenderBase.AppenderTracker<String> tracker2 = appender.getAppenderTracker();
        assertSame("Subsequent calls must return the same tracker instance", tracker1, tracker2);
    }
}
