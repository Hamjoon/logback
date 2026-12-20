package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_setMaxFlushTime_12_SBTest {

    /**
     * Simple concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise the {@code setMaxFlushTime} method.
     */
    private static class DummyAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need a concrete class for testing the setter/getter.
        }
    }

    @Test
    public void testSetMaxFlushTime() {
        DummyAsyncAppender appender = new DummyAsyncAppender();

        // Verify the default value is the one defined by Logback (usually 1000 ms)
        int defaultValue = appender.getMaxFlushTime();
        assertTrue("Default maxFlushTime should be non‑negative", defaultValue >= 0);

        // Change the maxFlushTime and verify the change is reflected.
        int newValue = 5_000; // 5 seconds
        appender.setMaxFlushTime(newValue);
        assertEquals("maxFlushTime should be updated by setMaxFlushTime", newValue, appender.getMaxFlushTime());

        // Setting to zero should also be accepted.
        appender.setMaxFlushTime(0);
        assertEquals("maxFlushTime should accept zero", 0, appender.getMaxFlushTime());

        // Negative values are technically allowed by the setter (no validation),
        // so we confirm the field stores the exact value supplied.
        int negativeValue = -123;
        appender.setMaxFlushTime(negativeValue);
        assertEquals("maxFlushTime should store negative values as supplied", negativeValue, appender.getMaxFlushTime());
    }
}
