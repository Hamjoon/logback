package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#getAppenderTracker()}.
 */
public class SiftingAppenderBase_getAppenderTracker_13_SBDTest {

    /**
     * Verify that {@code getAppenderTracker()} returns the same non‑null instance
     * after the appender has been started and that it is initially {@code null}
     * before start.
     */
    @Test
    public void testGetAppenderTracker() {
        // Create a concrete SiftingAppenderBase for the test
        TestSiftingAppender appender = new TestSiftingAppender();

        // Before start the tracker must be null
        assertNull("AppenderTracker should be null before start()", appender.getAppenderTracker());

        // Mock a discriminator – its behaviour is irrelevant for this test
        @SuppressWarnings("unchecked")
        Discriminator<String> discriminator = Mockito.mock(Discriminator.class);
        Mockito.when(discriminator.getDiscriminatingValue(Mockito.anyString())).thenReturn("key");
        appender.setDiscriminator(discriminator);

        // Start the appender – this creates the AppenderTracker internally
        appender.start();

        // After start the tracker must be non‑null
        AppenderTracker<String> tracker1 = appender.getAppenderTracker();
        assertNotNull("AppenderTracker should be created after start()", tracker1);

        // Subsequent calls must return the same instance
        AppenderTracker<String> tracker2 = appender.getAppenderTracker();
        assertSame("Subsequent calls must return the same AppenderTracker instance", tracker1, tracker2);
    }

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} required for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // Return a simple no‑op appender
            return new AppenderBase<String>() {
                @Override
                protected void append(String eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        protected void stopAppender(Appender<String> appender) {
            // No special stop logic needed for the test
            if (appender instanceof AppenderBase) {
                ((AppenderBase<?>) appender).stop();
            }
        }

        @Override
        protected Duration getTimeout() {
            // No timeout needed for this test
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // This test does not use end‑of‑life semantics
            return false;
        }
    }
}
