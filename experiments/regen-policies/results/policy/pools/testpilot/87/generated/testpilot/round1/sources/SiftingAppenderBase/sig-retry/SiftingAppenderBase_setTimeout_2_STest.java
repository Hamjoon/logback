package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link SiftingAppenderBase#setTimeout(Duration)}.
 */
public class SiftingAppenderBase_setTimeout_2_STest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and invoke the {@code setTimeout} method.
     */
    private static class DummySiftingAppender extends SiftingAppenderBase<AppenderBase<Object>> {

        @Override
        protected AppenderBase<Object> buildAppender(Object discriminatingValue) {
            // A no‑op appender – we never actually log in this test.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        public Discriminator<AppenderBase<Object>> getDiscriminator() {
            // Very simple discriminator that always returns the same key.
            return new Discriminator<AppenderBase<Object>>() {
                @Override
                public String getDiscriminatingValue(AppenderBase<Object> event) {
                    return "dummy-key";
                }

                @Override
                public String getKey() {
                    // The name of the discriminator property – not used in this test.
                    return "dummy-key";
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
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(AppenderBase<Object> appender) {
            // For the purpose of this test we never consider an appender to be at
            // end‑of‑life, so simply return false.
            return false;
        }
    }

    @Test
    public void testSetTimeout() {
        DummySiftingAppender appender = new DummySiftingAppender();

        // Define a timeout of 45 seconds.
        Duration expectedTimeout = Duration.buildBySeconds(45);

        // Apply the timeout via the method under test.
        appender.setTimeout(expectedTimeout);

        // Verify that the internal state reflects the value we set.
        assertEquals("The timeout set via setTimeout(Duration) should be returned by getTimeout()",
                expectedTimeout, appender.getTimeout());
    }
}
