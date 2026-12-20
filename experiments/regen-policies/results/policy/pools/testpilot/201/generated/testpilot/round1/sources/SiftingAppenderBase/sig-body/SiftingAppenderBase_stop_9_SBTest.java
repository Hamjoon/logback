package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests the {@link SiftingAppenderBase#stop()} implementation.
 */
public class SiftingAppenderBase_stop_9_SBTest {

    /**
     * Verifies that {@code stop()} stops all tracked appenders when the
     * {@link SiftingAppenderBase} is started, and does nothing when it is not started.
     */
    @Test
    public void testStop() {
        // ---------- case 1: appender is started ----------
        // create a concrete instance of the abstract class
        TestSiftingAppender startedAppender = new TestSiftingAppender();
        // start it so that isStarted() returns true
        startedAppender.start();

        // mock an appender that will be tracked
        @SuppressWarnings("unchecked")
        Appender<Object> mockTracked = (Appender<Object>) Mockito.mock(Appender.class);
        // add the mock to the internal tracker
        startedAppender.appenderTracker.addIfAbsent("key1", mockTracked);

        // invoke stop() – should stop the tracked appender
        startedAppender.stop();

        // verify that stop() was called exactly once on the mock
        Mockito.verify(mockTracked, Mockito.times(1)).stop();

        // ---------- case 2: appender is NOT started ----------
        TestSiftingAppender notStartedAppender = new TestSiftingAppender();

        @SuppressWarnings("unchecked")
        Appender<Object> mockNotStarted = (Appender<Object>) Mockito.mock(Appender.class);
        notStartedAppender.appenderTracker.addIfAbsent("key2", mockNotStarted);

        // invoke stop() while the appender is not started – should do nothing
        notStartedAppender.stop();

        // verify that stop() was never called on the mock
        Mockito.verify(mockNotStarted, Mockito.never()).stop();
    }

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} required for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // Not needed for this test – return null.
            return null;
        }
    }
}
