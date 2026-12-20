package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isNeverBlock_15_STest {

    // Minimal concrete implementation of the abstract AsyncAppenderBase
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }
    }

    @Test
    public void testIsNeverBlock() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // By default the flag should be false
        assertFalse("Default isNeverBlock should be false", appender.isNeverBlock());

        // Enable never‑block mode and verify
        appender.setNeverBlock(true);
        assertTrue("After setNeverBlock(true) isNeverBlock should be true", appender.isNeverBlock());

        // Disable again and verify
        appender.setNeverBlock(false);
        assertFalse("After setNeverBlock(false) isNeverBlock should be false", appender.isNeverBlock());
    }
}
