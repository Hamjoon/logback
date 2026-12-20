package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_SBDTest {

    // Minimal Discriminator implementation for the test
    static class TestDiscriminator implements Discriminator<String> {
        @Override
        public String getDiscriminatingValue(String event) {
            return "testValue";
        }

        @Override
        public String getKey() {
            return "testKey";
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }
    }

    // Concrete subclass of the abstract SiftingAppenderBase
    static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // Simple appender that does nothing
            return new AppenderBase<String>() {
                @Override
                protected void append(String eventObject) {
                    // no‑op
                }
            };
        }

        // The method in the superclass is public, so we must keep the same visibility
        @Override
        public Discriminator<String> getDiscriminator() {
            return new TestDiscriminator();
        }

        // New abstract method introduced in recent versions of SiftingAppenderBase
        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // For the purpose of this test we treat no event as marking end‑of‑life
            return false;
        }
    }

    @Test
    public void testGetAppenderTracker() {
        TestSiftingAppender appender = new TestSiftingAppender();

        // The tracker should be non‑null immediately after construction
        assertNotNull("AppenderTracker must not be null", appender.getAppenderTracker());

        // Multiple calls must return the same instance
        assertSame("Subsequent calls must return the same AppenderTracker instance",
                appender.getAppenderTracker(),
                appender.getAppenderTracker());

        // After starting the appender, the tracker should be started as well
        appender.start();
        // The AppenderTracker implements LifeCycle, so it should be started after the appender starts.
        // We simply verify that no exception is thrown when querying its state.
        assertTrue("AppenderTracker should be started after appender.start()",
                appender.getAppenderTracker().isStarted());

        // After stopping the appender, the tracker should be stopped
        appender.stop();
        assertFalse("AppenderTracker should be stopped after appender.stop()",
                appender.getAppenderTracker().isStarted());
    }
}
