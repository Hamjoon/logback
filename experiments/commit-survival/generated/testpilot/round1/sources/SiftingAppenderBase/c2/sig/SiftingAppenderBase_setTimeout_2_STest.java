package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_setTimeout_2_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * exposes the protected {@code timeout} field via a public getter so that
     * the test can verify the effect of {@code setTimeout(Duration)}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        // expose the protected timeout field for verification
        Duration getTimeout() {
            return this.timeout;
        }

        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // Return a no‑op appender – its behaviour is irrelevant for this test.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        protected Object getDiscriminator() {
            // Not used in this test.
            return null;
        }

        @Override
        protected void start() {
            // No special start logic needed for the test.
        }

        @Override
        protected void stop() {
            // No special stop logic needed for the test.
        }
    }

    @Test
    public void testSetTimeout() {
        // Arrange: create the concrete appender and a Duration instance.
        TestSiftingAppender appender = new TestSiftingAppender();
        Duration expected = Duration.buildBySeconds(15L);

        // Act: set the timeout.
        appender.setTimeout(expected);

        // Assert: the protected timeout field should now hold the supplied value.
        assertEquals("Timeout should be set to the provided Duration", expected, appender.getTimeout());
    }
}
