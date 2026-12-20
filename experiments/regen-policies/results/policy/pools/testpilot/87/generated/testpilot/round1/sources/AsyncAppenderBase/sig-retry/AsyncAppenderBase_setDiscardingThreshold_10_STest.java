package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AsyncAppenderBase#setDiscardingThreshold(int)}.
 */
public class AsyncAppenderBase_setDiscardingThreshold_10_STest {

    /**
     * A minimal concrete subclass exposing the protected {@code discardingThreshold}
     * field via a public getter so that we can assert its value.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        // No‑op implementations for abstract methods
        @Override
        protected void append(Object eventObject) {
            // No actual appending needed for this test
        }

        @Override
        public void start() {
            // No‑op
        }

        @Override
        public void stop() {
            // No‑op
        }

        public int getDiscardingThreshold() {
            return this.discardingThreshold;
        }
    }

    @Test
    public void testSetDiscardingThreshold() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Verify the default value (as defined in AsyncAppenderBase) is -1
        assertEquals("Default discardingThreshold should be -1", -1, appender.getDiscardingThreshold());

        // Set a positive threshold and verify it is stored correctly
        int newThreshold = 12345;
        appender.setDiscardingThreshold(newThreshold);
        assertEquals("discardingThreshold should be updated to the value passed to setDiscardingThreshold",
                newThreshold, appender.getDiscardingThreshold());

        // Set another value (including a negative one) to ensure the setter does not enforce range
        int anotherThreshold = -1;
        appender.setDiscardingThreshold(anotherThreshold);
        assertEquals("discardingThreshold should reflect the last value set, even if negative",
                anotherThreshold, appender.getDiscardingThreshold());
    }
}
