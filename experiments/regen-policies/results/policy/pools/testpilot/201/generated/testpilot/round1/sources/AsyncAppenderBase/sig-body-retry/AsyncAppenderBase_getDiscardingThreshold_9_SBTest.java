package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getDiscardingThreshold_9_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise the {@code getDiscardingThreshold()} / {@code setDiscardingThreshold(int)}
     * methods.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the discardingThreshold behaviour.
        }
    }

    @Test
    public void testGetDiscardingThreshold() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // 1. Verify the default value (as defined in AsyncAppenderBase) is -1.
        // The default in the current Logback implementation is -1, meaning
        // "no discarding". Adjust the expectation accordingly.
        assertEquals("Default discardingThreshold should be -1", -1, appender.getDiscardingThreshold());

        // 2. Change the threshold and verify the getter reflects the new value.
        int newThreshold = 123;
        appender.setDiscardingThreshold(newThreshold);
        assertEquals("DiscardingThreshold should reflect the value set via setter",
                newThreshold, appender.getDiscardingThreshold());

        // 3. Edge case: set to a negative value (the class does not guard against it,
        // but the getter should still return exactly what was set).
        int negativeThreshold = -1;
        appender.setDiscardingThreshold(negativeThreshold);
        assertEquals("DiscardingThreshold should return negative values if set",
                negativeThreshold, appender.getDiscardingThreshold());
    }
}
