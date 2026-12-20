package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_setMaxFlushTime_12_STest {

    @Test
    public void testSetMaxFlushTime() {
        // Create a concrete instance of the abstract AsyncAppenderBase
        TestAsyncAppender appender = new TestAsyncAppender();

        // The default value should be 0 (as defined in AsyncAppenderBase)
        assertEquals(0, appender.getMaxFlushTime());

        // Set a positive flush time and verify it is stored correctly
        appender.setMaxFlushTime(1234);
        assertEquals(1234, appender.getMaxFlushTime());

        // Setting to zero should be reflected as well
        appender.setMaxFlushTime(0);
        assertEquals(0, appender.getMaxFlushTime());

        // Setting a negative value – AsyncAppenderBase does not guard against it,
        // so the same value should be returned by the getter.
        appender.setMaxFlushTime(-10);
        assertEquals(-10, appender.getMaxFlushTime());
    }

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase}.
     * The {@code append} method is a no‑op because the test only
     * exercises the {@code setMaxFlushTime}/{@code getMaxFlushTime}
     * behaviour.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No operation – not needed for this test
        }
    }
}
