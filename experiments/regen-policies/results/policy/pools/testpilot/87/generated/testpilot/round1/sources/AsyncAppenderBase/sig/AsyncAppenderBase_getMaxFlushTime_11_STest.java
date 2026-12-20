package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getMaxFlushTime_11_STest {

    // Minimal concrete implementation of the abstract AsyncAppenderBase
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need a concrete class to exercise getMaxFlushTime()
        }
    }

    @Test
    public void testGetMaxFlushTime() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Verify the default value (as defined in AsyncAppenderBase)
        assertEquals("Default maxFlushTime should be 1000", 1000, appender.getMaxFlushTime());

        // Change the value and verify the getter reflects the change
        appender.setMaxFlushTime(2500);
        assertEquals("After setting, maxFlushTime should be 2500", 2500, appender.getMaxFlushTime());
    }
}
