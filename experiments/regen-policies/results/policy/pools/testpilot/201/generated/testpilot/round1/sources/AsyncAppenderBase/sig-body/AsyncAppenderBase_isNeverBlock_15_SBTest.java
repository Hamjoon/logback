package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isNeverBlock_15_SBTest {

    @Test
    public void testIsNeverBlock() {
        // Create a minimal concrete AsyncAppenderBase instance
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // By default the neverBlock flag should be false
        assertFalse("neverBlock should be false by default", appender.isNeverBlock());

        // Enable neverBlock and verify the getter reflects the change
        appender.setNeverBlock(true);
        assertTrue("neverBlock should be true after setNeverBlock(true)", appender.isNeverBlock());

        // Disable neverBlock again and verify
        appender.setNeverBlock(false);
        assertFalse("neverBlock should be false after setNeverBlock(false)", appender.isNeverBlock());
    }
}
