package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_SDTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} required for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> buildAppender(Object discriminatingValue) throws Exception {
            // Return a no‑op appender; the actual behaviour is irrelevant for this test.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }
    }

    @Test
    public void testGetAppenderTracker() {
        // Arrange: create a concrete instance of the abstract SiftingAppenderBase.
        TestSiftingAppender siftingAppender = new TestSiftingAppender();

        // Act: obtain the tracker twice.
        SiftingAppenderBase.AppenderTracker<Object> trackerFirst = siftingAppender.getAppenderTracker();
        SiftingAppenderBase.AppenderTracker<Object> trackerSecond = siftingAppender.getAppenderTracker();

        // Assert: the tracker is non‑null and the same instance is returned on subsequent calls.
        assertNotNull("AppenderTracker should not be null", trackerFirst);
        assertSame("Subsequent calls should return the same AppenderTracker instance",
                trackerFirst, trackerSecond);
    }
}
