package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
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
            protected Appender<Object> buildAppender(String discriminatingValue) {
                // Return a no‑op appender; its behaviour is irrelevant for the timeout test
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // Not needed for this test – simply return false
                return false;
            }
        };

        // Verify the default timeout (should be zero milliseconds)
        Duration defaultTimeout = appender.getTimeout();
        assertNotNull("Default timeout must not be null", defaultTimeout);
        assertEquals("Default timeout should be zero milliseconds", 0L, defaultTimeout.getMilliseconds());

        // Set a custom timeout and verify that the getter returns the same instance/value
        Duration customTimeout = Duration.valueOf("5 seconds");
        appender.setTimeout(customTimeout);

        Duration retrievedTimeout = appender.getTimeout();
        assertSame("Getter should return the exact instance set via setter", customTimeout, retrievedTimeout);
        assertEquals("Custom timeout should be 5000 milliseconds", 5000L, retrievedTimeout.getMilliseconds());
    }
}
