package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AsyncAppenderBase#setMaxFlushTime(int)}.
 */
public class AsyncAppenderBase_setMaxFlushTime_11_SBTest {

    /**
     * Simple concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise the {@code setMaxFlushTime} method.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the configuration behaviour.
        }
    }

    @Test
    public void testSetMaxFlushTime() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Verify the default value (as defined in AsyncAppenderBase)
        int defaultMaxFlushTime = appender.getMaxFlushTime();
        assertTrue("Default maxFlushTime should be positive", defaultMaxFlushTime > 0);

        // Change the value and verify that the getter reflects the change
        int newValue = 5_000; // 5 seconds
        appender.setMaxFlushTime(newValue);
        assertEquals("maxFlushTime should be updated to the new value", newValue, appender.getMaxFlushTime());

        // Setting a zero value should be accepted (the class does not guard against it)
        appender.setMaxFlushTime(0);
        assertEquals("maxFlushTime should accept zero", 0, appender.getMaxFlushTime());

        // Setting a negative value should also be stored as‑is (no validation in the setter)
        int negativeValue = -123;
        appender.setMaxFlushTime(negativeValue);
        assertEquals("maxFlushTime should store negative values unchanged", negativeValue, appender.getMaxFlushTime());
    }
}
