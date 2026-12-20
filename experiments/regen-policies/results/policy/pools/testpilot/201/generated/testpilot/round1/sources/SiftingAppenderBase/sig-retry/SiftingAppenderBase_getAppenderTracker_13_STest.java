package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.util.Collection;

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

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // For the purpose of this test we never consider an event as marking end‑of‑life.
            return false;
        }
    }

    @Test
    public void testGetAppenderTracker() throws Exception {
        TestSiftingAppender appender = new TestSiftingAppender();

        // First call should create a non‑null tracker.
        Object tracker1 = appender.getAppenderTracker();
        assertNotNull("Tracker should not be null on first call", tracker1);

        // The tracker should initially contain no appenders.
        Method getAllAppenders = tracker1.getClass()
                                         .getDeclaredMethod("getAllAppenders");
        getAllAppenders.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<Object> allAppenders = (Collection<Object>) getAllAppenders.invoke(tracker1);
        assertThat("Tracker should be empty initially", allAppenders, Matchers.empty());

        // Subsequent calls must return the same instance (lazy‑initialised singleton).
        Object tracker2 = appender.getAppenderTracker();
        assertSame("Subsequent calls must return the same tracker instance", tracker1, tracker2);
    }
}
