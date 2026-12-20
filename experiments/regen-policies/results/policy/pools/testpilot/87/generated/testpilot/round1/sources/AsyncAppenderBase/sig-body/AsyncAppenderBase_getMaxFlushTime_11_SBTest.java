package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getMaxFlushTime_11_SBTest {

    /**
     * Verifies that {@link AsyncAppenderBase#getMaxFlushTime()} returns the
     * default value defined by the class and that the value can be changed
     * via {@link AsyncAppenderBase#setMaxFlushTime(int)}.
     */
    @Test
    public void testGetMaxFlushTime() {
        // Create a concrete instance of the abstract AsyncAppenderBase.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            // No additional behaviour needed for this test.
        };

        // The default maxFlushTime in Logback is 1000 ms.
        int defaultMaxFlushTime = 1000;
        assertEquals("Default maxFlushTime should be " + defaultMaxFlushTime,
                defaultMaxFlushTime, appender.getMaxFlushTime());

        // Change the maxFlushTime and verify the getter reflects the new value.
        int newMaxFlushTime = 2500;
        appender.setMaxFlushTime(newMaxFlushTime);
        assertEquals("maxFlushTime after setter should be " + newMaxFlushTime,
                newMaxFlushTime, appender.getMaxFlushTime());
    }
}
