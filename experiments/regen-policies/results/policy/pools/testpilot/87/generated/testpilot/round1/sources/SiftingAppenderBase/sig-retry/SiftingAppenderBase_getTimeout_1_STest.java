package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.TimeUnit;

public class SiftingAppenderBase_getTimeout_1_STest {

    @Test
    public void testGetTimeout() {
        // Create a minimal concrete subclass of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> createAppender(String discriminatingValue) {
                // Not needed for this test
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // Not needed for this test
                return false;
            }
        };

        // Verify the default timeout (Logback defines it as a zero‑length Duration)
        Duration defaultTimeout = new Duration(0, TimeUnit.MILLISECONDS);
        assertEquals("Default timeout should be 0", defaultTimeout, appender.getTimeout());

        // Set a custom timeout and verify that getTimeout returns the new value
        Duration customTimeout = new Duration(5, TimeUnit.SECONDS);
        appender.setTimeout(customTimeout);
        assertEquals("Timeout should reflect the value set via setTimeout", customTimeout, appender.getTimeout());
    }
}
