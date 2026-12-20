package ch.qos.logback.core.sift;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setTimeout_2_SBTest {

    @Test
    public void testSetTimeout() throws Exception {
        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // simple implementation for testing
                return false;
            }
        };

        // 1. Verify that a non‑null Duration is stored correctly
        Duration fiveSeconds = Duration.buildBySeconds(5);
        appender.setTimeout(fiveSeconds);

        Field timeoutField = SiftingAppenderBase.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        Object stored = timeoutField.get(appender);
        assertSame("Timeout should be the same instance that was set", fiveSeconds, stored);

        // 2. Verify that setting null clears the timeout
        appender.setTimeout(null);
        Object cleared = timeoutField.get(appender);
        assertNull("Timeout should be null after setting null", cleared);
    }
}
