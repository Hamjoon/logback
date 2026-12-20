package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#getAppenderTracker()}.
 */
public class SiftingAppenderBase_getAppenderTracker_13_SBDTest {

    /**
     * Verifies that the appender tracker is {@code null} before the appender is started,
     * becomes non‑null after {@code start()}, and that repeated calls return the same instance.
     */
    @Test
    public void testGetAppenderTracker() {
        // Create a concrete instance of the abstract SiftingAppenderBase
        TestSiftingAppender appender = new TestSiftingAppender();

        // Before start() the tracker should be null
        assertNull("AppenderTracker should be null before start()", appender.getAppenderTracker());

        // Provide a minimal discriminator so that start() succeeds
        @SuppressWarnings("unchecked")
        Discriminator<Object> disc = Mockito.mock(Discriminator.class);
        Mockito.when(disc.getDiscriminatingValue(Mockito.any())).thenReturn("default");
        Mockito.when(disc.getKey()).thenReturn("key");
        appender.setDiscriminator(disc);

        // Start the appender – this creates the AppenderTracker internally
        appender.start();

        // After start() the tracker must be non‑null
        Object tracker = appender.getAppenderTracker();
        assertNotNull("AppenderTracker should be non‑null after start()", tracker);

        // Subsequent calls must return the same instance
        assertSame("Subsequent calls must return the same AppenderTracker instance",
                tracker, appender.getAppenderTracker());
    }

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} for testing purposes.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected Appender<Object> buildAppender(Object event) {
            // Return a simple no‑op appender
            AppenderBase<Object> a = new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
            a.setContext(getContext());
            a.start();
            return a;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // For the purpose of this test we never consider an event as end‑of‑life
            return false;
        }
    }
}
