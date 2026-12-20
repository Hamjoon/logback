package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link SiftingAppenderBase#stop()} implementation.
 */
public class SiftingAppenderBase_stop_9_SBTest {

    /**
     * Verifies that {@code stop()} stops all tracked appenders when the
     * {@link SiftingAppenderBase} is started, and does nothing when it is not started.
     */
    @Test
    public void testStop() throws Exception {
        // ---------- case 1: appender is started ----------
        TestSiftingAppender startedAppender = new TestSiftingAppender();
        startedAppender.start(); // makes isStarted() return true

        @SuppressWarnings("unchecked")
        Appender<Object> mockTracked = (Appender<Object>) Mockito.mock(Appender.class);
        // add the mock to the internal tracker via reflection (the tracker field is private in recent Logback versions)
        addToTracker(startedAppender, "key1", mockTracked);

        // invoke stop() – should stop the tracked appender
        startedAppender.stop();

        // verify that stop() was called exactly once on the mock
        Mockito.verify(mockTracked, Mockito.times(1)).stop();

        // ---------- case 2: appender is NOT started ----------
        TestSiftingAppender notStartedAppender = new TestSiftingAppender();

        @SuppressWarnings("unchecked")
        Appender<Object> mockNotStarted = (Appender<Object>) Mockito.mock(Appender.class);
        addToTracker(notStartedAppender, "key2", mockNotStarted);

        // invoke stop() while the appender is not started – should do nothing
        notStartedAppender.stop();

        // verify that stop() was never called on the mock
        Mockito.verify(mockNotStarted, Mockito.never()).stop();
    }

    /**
     * Uses reflection to add an appender to the {@code appenderTracker} of a {@link SiftingAppenderBase}
     * instance. This works regardless of the visibility of the {@code appenderTracker} field or its
     * {@code addIfAbsent} method.
     */
    private static void addToTracker(SiftingAppenderBase<Object> appender,
                                    String key,
                                    Appender<Object> appenderToAdd) throws Exception {
        // obtain the private field 'appenderTracker' from SiftingAppenderBase
        Field trackerField = SiftingAppenderBase.class.getDeclaredField("appenderTracker");
        trackerField.setAccessible(true);
        Object tracker = trackerField.get(appender);

        // invoke the 'addIfAbsent' method on the tracker
        Method addIfAbsent = tracker.getClass()
                .getMethod("addIfAbsent", String.class, Appender.class);
        addIfAbsent.invoke(tracker, key, appenderToAdd);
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

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // Not needed for this test – simply return false.
            return false;
        }
    }
}
