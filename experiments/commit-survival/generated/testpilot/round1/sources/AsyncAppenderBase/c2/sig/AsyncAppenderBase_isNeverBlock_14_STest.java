package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isNeverBlock_14_STest {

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

        // Default value should be false
        assertFalse("Default neverBlock should be false", appender.isNeverBlock());

        // After setting to true, the getter must reflect the change
        appender.setNeverBlock(true);
        assertTrue("neverBlock should be true after setNeverBlock(true)", appender.isNeverBlock());

        // Reset to false and verify again
        appender.setNeverBlock(false);
        assertFalse("neverBlock should be false after setNeverBlock(false)", appender.isNeverBlock());
    }
}
