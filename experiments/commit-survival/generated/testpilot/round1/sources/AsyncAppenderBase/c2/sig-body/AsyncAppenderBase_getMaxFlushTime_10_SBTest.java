package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getMaxFlushTime_10_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise the {@code getMaxFlushTime()} method.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the configuration getters/setters.
        }
    }

    @Test
    public void testGetMaxFlushTime() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // The default value defined in AsyncAppenderBase is 1000 ms.
        assertEquals("Default maxFlushTime should be 1000 ms", 1000, appender.getMaxFlushTime());

        // Change the value via the public setter and verify the getter reflects it.
        int newFlushTime = 2500;
        appender.setMaxFlushTime(newFlushTime);
        assertEquals("maxFlushTime should reflect the value set via setMaxFlushTime",
                newFlushTime, appender.getMaxFlushTime());
    }
}
