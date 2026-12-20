package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getMaxFlushTime_10_STest {

    // A minimal concrete subclass of AsyncAppenderBase for testing purposes.
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be instantiable.
        }
    }

    @Test
    public void testGetMaxFlushTime() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Verify the default maxFlushTime (as defined in Logback's source, 1000 ms).
        int defaultFlushTime = appender.getMaxFlushTime();
        assertEquals("Default maxFlushTime should be 1000 ms", 1000, defaultFlushTime);

        // Change the maxFlushTime via the public setter and verify the getter reflects the change.
        appender.setMaxFlushTime(2500);
        assertEquals("maxFlushTime should reflect the value set via setMaxFlushTime", 2500,
                appender.getMaxFlushTime());

        // Edge case: setting to zero (meaning no waiting) should be returned correctly.
        appender.setMaxFlushTime(0);
        assertEquals("maxFlushTime should be 0 after setting to zero", 0, appender.getMaxFlushTime());

        // Negative values are allowed by the setter (Logback does not guard against them);
        // ensure the getter returns the exact value supplied.
        appender.setMaxFlushTime(-123);
        assertEquals("maxFlushTime should return the negative value set", -123,
                appender.getMaxFlushTime());
    }
}
