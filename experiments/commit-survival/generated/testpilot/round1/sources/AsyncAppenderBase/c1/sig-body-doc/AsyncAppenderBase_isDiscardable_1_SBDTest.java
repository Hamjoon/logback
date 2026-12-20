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
            // No-op: we are not testing actual appending.
        }

        boolean callIsDiscardable(Object event) {
            return super.isDiscardable(event);
        }
    }

    @Test
    public void testIsDiscardable() {
        TestAsyncAppender appender = new TestAsyncAppender();
        Object dummyEvent = new Object();

        // The base implementation of isDiscardable should always return false.
        assertFalse("Base AsyncAppenderBase should consider events non‑discardable",
                appender.callIsDiscardable(dummyEvent));
    }
}
