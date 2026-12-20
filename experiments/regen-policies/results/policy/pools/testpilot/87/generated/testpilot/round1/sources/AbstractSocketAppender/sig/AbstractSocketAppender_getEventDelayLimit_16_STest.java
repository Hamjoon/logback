package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getEventDelayLimit_16_STest {

    @Test
    public void testGetEventDelayLimit() {
        // Create a minimal concrete subclass of the abstract class
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }
        };

        // Verify the default value (should be zero milliseconds)
        Duration defaultDelay = appender.getEventDelayLimit();
        assertNotNull("Default eventDelayLimit should not be null", defaultDelay);
        assertEquals("Default eventDelayLimit should be zero milliseconds",
                0L, defaultDelay.getMilliseconds());

        // Set a custom Duration and verify the getter returns the same instance
        Duration customDelay = Duration.buildByMilliseconds(123);
        appender.setEventDelayLimit(customDelay);
        Duration retrievedDelay = appender.getEventDelayLimit();
        assertSame("Getter should return the exact Duration instance set via setter",
                customDelay, retrievedDelay);
    }
}
