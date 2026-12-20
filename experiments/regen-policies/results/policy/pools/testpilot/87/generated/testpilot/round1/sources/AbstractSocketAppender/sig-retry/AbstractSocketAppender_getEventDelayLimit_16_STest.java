package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getEventDelayLimit_16_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * that supplies the required abstract members for the test.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op – we are not testing the actual appending logic
        }

        @Override
        public void start() {
            // no‑op – start/stop are not relevant for this test
        }

        @Override
        public void stop() {
            // no‑op
        }

        /**
         * {@code getPST()} is the only abstract method that the
         * {@code AbstractSocketAppender} declares besides the ones
         * overridden above.  For the purpose of this unit test we can
         * safely return {@code null} because the method is never
         * invoked.
         */
        @Override
        protected PST getPST() {
            return null;
        }
    }

    @Test
    public void testGetEventDelayLimit() {
        // instantiate the concrete test appender
        AbstractSocketAppender<Object> appender = new TestAppender();

        // -----------------------------------------------------------------
        // Verify the default value (should be zero milliseconds)
        // -----------------------------------------------------------------
        Duration defaultDelay = appender.getEventDelayLimit();
        assertNotNull("Default eventDelayLimit should not be null", defaultDelay);
        assertEquals(
                "Default eventDelayLimit should be zero milliseconds",
                0L,
                defaultDelay.getMilliseconds()
        );

        // -----------------------------------------------------------------
        // Set a custom Duration and verify the getter returns the same instance
        // -----------------------------------------------------------------
        Duration customDelay = Duration.buildByMilliseconds(123);
        appender.setEventDelayLimit(customDelay);
        Duration retrievedDelay = appender.getEventDelayLimit();
        assertSame(
                "Getter should return the exact Duration instance set via setter",
                customDelay,
                retrievedDelay
        );
    }
}
