package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getTimeout_1_SBTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and exercise the {@code getTimeout()} method.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        public TestSiftingAppender() {
            // Provide a simple discriminator that always returns the same key.
            setDiscriminator(new Discriminator<Object>() {
                @Override
                public String getDiscriminatingValue(Object event) {
                    return "fixedKey";
                }

                @Override
                public void start() {
                }

                @Override
                public void stop() {
                }

                @Override
                public boolean isStarted() {
                    return true;
                }

                @Override
                public void setKey(String key) {
                }

                @Override
                public String getKey() {
                    return "key";
                }
            });
        }

        @Override
        protected Appender<Object> createAppender(String discriminatingValue) {
            // Return a no‑op appender; its behaviour is irrelevant for this test.
            AppenderBase<Object> appender = new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
            appender.setName("appender-" + discriminatingValue);
            appender.start();
            return appender;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // For the purpose of this test the event does not mark the end of life.
            return false;
        }
    }

    @Test
    public void testGetTimeout() {
        TestSiftingAppender appender = new TestSiftingAppender();

        // Set a specific timeout value.
        Duration expected = new Duration(1234L); // 1.234 seconds
        appender.setTimeout(expected);

        // Verify that getTimeout returns the same instance that was set.
        Duration actual = appender.getTimeout();
        assertSame(
                "The timeout returned by getTimeout() should be the same instance set via setTimeout()",
                expected,
                actual);
    }
}
