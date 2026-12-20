package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isNeverBlock_14_SBTest {

    @Test
    public void testIsNeverBlock() {
        // Create a minimal concrete instance of the abstract AsyncAppenderBase
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // By default the neverBlock flag should be false
        assertFalse("Default neverBlock should be false", appender.isNeverBlock());

        // Set the flag to true and verify the getter reflects the change
        appender.setNeverBlock(true);
        assertTrue("neverBlock should be true after setting to true", appender.isNeverBlock());

        // Reset the flag to false and verify again
        appender.setNeverBlock(false);
        assertFalse("neverBlock should be false after resetting to false", appender.isNeverBlock());
    }
}
