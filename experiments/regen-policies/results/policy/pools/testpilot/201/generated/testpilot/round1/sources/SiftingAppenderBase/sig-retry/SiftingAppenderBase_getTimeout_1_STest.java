package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getTimeout_1_STest {

    @Test
    public void testGetTimeout() {
        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(Object discriminatingValue) {
                // Minimal no‑op appender required for the abstract method
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // For the purpose of this test the event does not mark end‑of‑life
                return false;
            }
        };

        // 1. Verify the default timeout (as defined by Logback) is zero seconds
        Duration defaultTimeout = Duration.buildBySeconds(0);
        assertEquals("Default timeout should be zero seconds", defaultTimeout, appender.getTimeout());

        // 2. Set a custom timeout and verify that getTimeout returns the same instance
        Duration customTimeout = Duration.buildByMilliseconds(5000);
        appender.setTimeout(customTimeout);
        assertSame("Timeout should be the instance that was set", customTimeout, appender.getTimeout());
    }
}
