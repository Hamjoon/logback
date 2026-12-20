package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getEventDelayLimit_16_SBTest {

    @Test
    public void testGetEventDelayLimit() {
        // Create a minimal concrete subclass of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing.
            }
        };

        // Verify the default value (should be a zero duration).
        Duration defaultDelay = appender.getEventDelayLimit();
        assertNotNull("Default eventDelayLimit must not be null", defaultDelay);
        assertEquals("Default eventDelayLimit should be zero", Duration.buildDuration("0"), defaultDelay);

        // Set a custom duration and verify the getter returns the same instance.
        Duration customDelay = Duration.buildDuration("2 seconds");
        appender.setEventDelayLimit(customDelay);
        assertSame("Getter should return the exact instance set via setter", customDelay, appender.getEventDelayLimit());
    }
}
