package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isNeverBlock_14_STest {

    // Minimal concrete implementation of the abstract AsyncAppenderBase
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op for testing isNeverBlock()
        }
    }

    @Test
    public void testIsNeverBlock() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // By default the flag should be false
        assertFalse("Default neverBlock should be false", appender.isNeverBlock());

        // Setting to true should be reflected
        appender.setNeverBlock(true);
        assertTrue("neverBlock should be true after setNeverBlock(true)", appender.isNeverBlock());

        // Setting back to false should be reflected
        appender.setNeverBlock(false);
        assertFalse("neverBlock should be false after setNeverBlock(false)", appender.isNeverBlock());
    }
}
