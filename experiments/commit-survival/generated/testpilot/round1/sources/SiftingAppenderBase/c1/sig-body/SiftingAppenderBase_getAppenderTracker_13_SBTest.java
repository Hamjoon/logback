package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SiftingAppenderBase_getAppenderTracker_13_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * supplies the required abstract methods with no‑op behaviour.
     */
    private static class DummySiftingAppender extends SiftingAppenderBase<Object> {
        private static final long serialVersionUID = 1L;

        @Override
        protected Discriminator<Object> getDiscriminator() {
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

        // Assert: the tracker is non‑null, of the expected inner type,
        // and the same instance is returned on repeated calls.
        assertNotNull("AppenderTracker should be initialised after start()", appender.getAppenderTracker());
        assertThat(appender.getAppenderTracker(),
                instanceOf(SiftingAppenderBase.AppenderTracker.class));

        // The method should be idempotent – repeated calls return the same object.
        assertSame("Repeated calls must return the same AppenderTracker instance",
                appender.getAppenderTracker(),
                appender.getAppenderTracker());

        // Clean up.
        appender.stop();
    }
}
