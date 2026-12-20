package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getTimeout_1_SBTest {

    @Test
    public void testGetTimeout() {
        // Create a minimal concrete subclass of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // For the purpose of this test we can simply return false
                return false;
            }
        };

        // 1. Verify the default timeout is null
        assertNull("The default timeout should be null", appender.getTimeout());

        // 2. Set a specific timeout and verify that getTimeout returns the same value
        Duration expected = Duration.buildByMilliseconds(1234);
        appender.setTimeout(expected);

        // The returned instance should be the same (reference equality)
        assertSame("getTimeout should return the exact instance set via setTimeout", expected, appender.getTimeout());

        // And it should be equal according to Duration's equals implementation
        assertEquals("The timeout value returned by getTimeout should equal the value set", expected, appender.getTimeout());
    }
}
