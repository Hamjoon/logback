package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_SDTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} required for testing.
     * <p>
     * The current Logback version adds the abstract method {@code eventMarksEndOfLife(E)} and
     * makes {@code AppenderTracker} a package‑private class.  To keep the test simple we
     * <ul>
     *   <li>implement {@code eventMarksEndOfLife}</li>
     *   <li>expose the tracker via a public {@code getTracker()} method that returns {@code Object}</li>
     * </ul>
     * This allows the test to verify that the same tracker instance is returned on successive calls.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected Appender<Object> buildAppender(Object discriminatingValue) throws Exception {
            // No‑op appender – its behaviour is irrelevant for this test.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        /**
         * New abstract method introduced in recent Logback releases.
         * For the purpose of this test we simply return {@code false}.
         */
        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        /**
         * Exposes the (package‑private) {@code AppenderTracker} as an {@code Object}
         * so the test can perform null‑checks and identity checks without needing the
         * concrete type.
         */
        public Object getTracker() {
            return super.getAppenderTracker();
        }
    }

    @Test
    public void testGetAppenderTracker() {
        // Arrange: create a concrete instance of the abstract SiftingAppenderBase.
        TestSiftingAppender siftingAppender = new TestSiftingAppender();

        // Act: obtain the tracker twice via the public wrapper.
        Object trackerFirst = siftingAppender.getTracker();
        Object trackerSecond = siftingAppender.getTracker();

        // Assert: the tracker is non‑null and the same instance is returned on subsequent calls.
        assertNotNull("AppenderTracker should not be null", trackerFirst);
        assertSame("Subsequent calls should return the same AppenderTracker instance",
                trackerFirst, trackerSecond);
    }
}
