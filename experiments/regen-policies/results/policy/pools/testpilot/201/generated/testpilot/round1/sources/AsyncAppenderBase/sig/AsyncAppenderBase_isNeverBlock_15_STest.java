package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isNeverBlock_15_STest {

    @Test
    public void testIsNeverBlock() {
        // Create a minimal concrete AsyncAppenderBase instance
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // By default the flag should be false
        assertFalse("Default isNeverBlock should be false", appender.isNeverBlock());

        // Enable never‑block mode and verify
        appender.setNeverBlock(true);
        assertTrue("isNeverBlock should return true after setNeverBlock(true)", appender.isNeverBlock());

        // Disable never‑block mode and verify again
        appender.setNeverBlock(false);
        assertFalse("isNeverBlock should return false after setNeverBlock(false)", appender.isNeverBlock());
    }
}
