package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getTimeout_1_STest {

    @Test
    public void testGetTimeout() {
        // Create a minimal concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            public Discriminator<Object> getDiscriminator() {
                // Not needed for this test
                return null;
            }

            @Override
            public Appender<Object> buildAppender(String discriminatingValue) {
                // Not needed for this test
                return null;
            }

            @Override
            public boolean eventMarksEndOfLife(Object event) {
                // Not needed for this test
                return false;
            }
        };

        // 1. Verify the default timeout (should be non‑null and zero milliseconds)
        Duration defaultTimeout = appender.getTimeout();
        assertNotNull("Default timeout must not be null", defaultTimeout);
        assertEquals("Default timeout should be zero milliseconds",
                0L, defaultTimeout.getMilliseconds());

        // 2. Set a custom timeout and verify that getTimeout returns the new value
        Duration customTimeout = Duration.valueOf("5 seconds");
        appender.setTimeout(customTimeout);
        assertSame("getTimeout should return the exact Duration instance set via setTimeout",
                customTimeout, appender.getTimeout());
    }
}
