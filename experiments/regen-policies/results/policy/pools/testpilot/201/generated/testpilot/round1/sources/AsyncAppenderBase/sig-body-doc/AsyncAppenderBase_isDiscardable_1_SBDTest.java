package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isDiscardable_1_SBDTest {

    /**
     * Concrete subclass exposing the protected {@code isDiscardable} method.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op for testing purposes.
        }

        /**
         * Public wrapper to invoke the protected method from the test.
         */
        public boolean isDiscardablePublic(Object eventObject) {
            return super.isDiscardable(eventObject);
        }
    }

    @Test
    public void testIsDiscardable() {
        TestAsyncAppender appender = new TestAsyncAppender();
        // The base implementation should always return false regardless of the event.
        assertFalse("Base AsyncAppenderBase should not consider events discardable",
                appender.isDiscardablePublic(new Object()));
    }
}
