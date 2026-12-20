package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setTimeout_2_STest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} that
     * implements the newly‑added abstract methods. The implementation is
     * deliberately simple because the test only cares about the {@code timeout}
     * handling.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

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
        public Object getDiscriminator() {
            // Not used in this test.
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // Not used in this test.
            return false;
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
        assertEquals("Timeout should be set to the provided Duration",
                     expected, appender.getTimeout());
    }
}
