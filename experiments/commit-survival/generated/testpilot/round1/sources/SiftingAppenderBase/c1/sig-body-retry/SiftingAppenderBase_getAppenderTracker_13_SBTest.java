package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_SBTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} that
     * supplies the required abstract methods with no‑op behaviour.
     */
    private static class DummySiftingAppender extends SiftingAppenderBase<Object> {
        private static final long serialVersionUID = 1L;

        @Override
        public Discriminator<Object> getDiscriminator() {
            // Not used in this test because we set the discriminator directly.
            return null;
        }

        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // Return a simple no‑op appender.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // No special life‑cycle handling required for the test.
            return false;
        }
    }

    @Test
    public void testGetAppenderTracker() {
        // Arrange: create the appender and inject a dummy discriminator.
        DummySiftingAppender appender = new DummySiftingAppender();
        appender.setName("dummy");
        appender.setDiscriminator(new Discriminator<Object>() {
            @Override
            public String getDiscriminatingValue(Object event) {
                return "key";
            }

            @Override
            public String getKey() {
                // The key name used by the discriminator (not important for the test).
                return "testKey";
            }

            @Override
            public boolean isStarted() {
                return true;
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }
        });

        // Act: start the appender which initialises the internal tracker.
        appender.start();

        // Assert: the tracker is non‑null and the same instance is returned on repeated calls.
        assertNotNull("AppenderTracker should be initialised after start()", appender.getAppenderTracker());
        assertSame("Repeated calls must return the same AppenderTracker instance",
                appender.getAppenderTracker(),
                appender.getAppenderTracker());

        // Clean up.
        appender.stop();
    }
}
