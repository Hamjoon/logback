package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_SDTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and invoke the protected {@code getAppenderTracker()} method.
     */
    private static class ConcreteSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected Appender<Object> buildAppender(Object discriminatingValue) {
            // For this test we do not need a real appender.
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // No special lifecycle handling is required for the test.
            return false;
        }

        @Override
        public void start() {
            // No‑op – the base class start() logic is not required for this test.
        }

        @Override
        public void stop() {
            // No‑op – the base class stop() logic is not required for this test.
        }
    }

    @Test
    public void testGetAppenderTracker() throws Exception {
        ConcreteSiftingAppender appender = new ConcreteSiftingAppender();

        // 1. Verify the private field is initially null.
        Field trackerField = SiftingAppenderBase.class.getDeclaredField("appenderTracker");
        trackerField.setAccessible(true);
        assertNull("appenderTracker should be null before first access", trackerField.get(appender));

        // 2. First call creates a new tracker.
        SiftingAppenderBase.AppenderTracker<Object> tracker1 = appender.getAppenderTracker();
        assertNotNull("First call to getAppenderTracker() must return a non‑null tracker", tracker1);

        // 3. The private field should now hold the same instance.
        Object fieldValue = trackerField.get(appender);
        assertSame("Private field should reference the tracker returned by getAppenderTracker()", tracker1, fieldValue);

        // 4. Subsequent calls must return the same instance (no new tracker created).
        SiftingAppenderBase.AppenderTracker<Object> tracker2 = appender.getAppenderTracker();
        assertSame("Subsequent calls must return the same tracker instance", tracker1, tracker2);
    }
}
