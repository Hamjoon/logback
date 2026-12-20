package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.AppenderTracker;
import org.junit.Test;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_SBTest {

    @Test
    public void testGetAppenderTracker() {
        // Create a minimal concrete subclass of SiftingAppenderBase
        SiftingAppenderBase<Object> sut = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(String discriminatingValue) {
                // Return a no‑op appender; its behaviour is irrelevant for this test
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(String discriminatingValue) {
                // No special end‑of‑life handling needed for the test
                return false;
            }
        };

        // The tracker should be instantiated during construction and never be null
        AppenderTracker<String> firstCall = sut.getAppenderTracker();
        assertNotNull("AppenderTracker should not be null on first call", firstCall);

        // Subsequent calls must return the same instance (no new tracker created)
        AppenderTracker<String> secondCall = sut.getAppenderTracker();
        assertSame("Subsequent calls must return the same AppenderTracker instance",
                firstCall, secondCall);
    }
}
