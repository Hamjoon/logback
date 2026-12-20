package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.AppenderTracker;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_SBDTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * supplies the abstract methods with no‑op stubs. This allows us to
     * instantiate the class and exercise {@code getAppenderTracker()}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected Appender<String> buildAppender(String event) {
            // Return a simple no‑op appender.
            return new AppenderBase<String>() {
                @Override
                protected void append(String e) {
                    // no‑op
                }
            };
        }

        @Override
        public Discriminator<String> getDiscriminator() {
            // Return a trivial discriminator that always yields the same key.
            return new Discriminator<String>() {
                @Override
                public String getDiscriminatingValue(String event) {
                    return "staticKey";
                }

                @Override
                public String getKey() {
                    return "staticKey";
                }

                @Override
                public void start() {
                    // no‑op
                }

                @Override
                public void stop() {
                    // no‑op
                }

                @Override
                public boolean isStarted() {
                    return true;
                }
            };
        }

        /**
         * Indicates whether the given event marks the end of life for the
         * appender that would be created for its discriminating value.
         * For the purposes of this test we simply return {@code false}.
         */
        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }
    }

    @Test
    public void testGetAppenderTracker() {
        // Arrange: create and start the concrete sifting appender.
        TestSiftingAppender siftingAppender = new TestSiftingAppender();
        siftingAppender.start();

        // Act: retrieve the tracker twice.
        AppenderTracker<String> trackerFirst = siftingAppender.getAppenderTracker();
        AppenderTracker<String> trackerSecond = siftingAppender.getAppenderTracker();

        // Assert: the tracker is non‑null and the same instance is returned each call.
        assertNotNull("AppenderTracker should be instantiated after start()", trackerFirst);
        assertSame("Subsequent calls should return the same AppenderTracker instance",
                trackerFirst, trackerSecond);

        // Clean up.
        siftingAppender.stop();
    }
}
