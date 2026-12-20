package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_SBTest {

    /**
     * Verify that {@link SiftingAppenderBase#getAppenderTracker()} returns a non‑null
     * tracker and that repeated calls return the exact same instance.
     */
    @Test
    public void testGetAppenderTracker() {
        // Create a minimal concrete implementation of the abstract SiftingAppenderBase.
        SiftingAppenderBase<String> appender = new SiftingAppenderBase<String>() {
            @Override
            protected String discriminatingValue(String event) {
                // Simple deterministic discriminator for the test.
                return "default";
            }

            @Override
            protected Appender<String> buildAppender(String discriminatingValue) {
                // Return a no‑op appender; its behaviour is irrelevant for this test.
                return new AppenderBase<String>() {
                    @Override
                    protected void append(String eventObject) {
                        // no‑op
                    }
                };
            }
        };

        // The tracker should be instantiated lazily (or eagerly) but must never be null.
        SiftingAppenderBase.AppenderTracker<String> firstCall = appender.getAppenderTracker();
        assertNotNull("AppenderTracker should not be null on first call", firstCall);

        // Subsequent calls must return the same object (identity equality).
        SiftingAppenderBase.AppenderTracker<String> secondCall = appender.getAppenderTracker();
        assertSame("Subsequent calls to getAppenderTracker() must return the same instance",
                firstCall, secondCall);
    }
}
