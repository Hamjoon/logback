package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getTimeout_1_SBTest {

    @Test
    public void testGetTimeout() {
        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(Object discriminatingValue) {
                // Minimal no‑op appender implementation
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no operation
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(Object discriminatingValue) {
                // For testing purposes we never treat an event as end‑of‑life
                return false;
            }
        };

        // By default the timeout should be null
        assertNull("Default timeout must be null", appender.getTimeout());

        // Set a specific timeout and verify that the getter returns the same value
        Duration timeout = new Duration(5_000L); // 5 seconds
        appender.setTimeout(timeout);
        assertSame("Getter should return the exact Duration instance set via setter",
                timeout, appender.getTimeout());
    }
}
