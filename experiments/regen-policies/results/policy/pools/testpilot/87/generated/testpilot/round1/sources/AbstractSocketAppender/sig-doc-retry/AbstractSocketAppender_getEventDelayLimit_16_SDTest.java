package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getEventDelayLimit_16_SDTest {

    @Test
    public void testGetEventDelayLimit() {
        // Create a minimal concrete subclass of the abstract appender
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }

            @Override
            protected OutputStream getPST() throws IOException {
                // Return a dummy output stream; the actual content is irrelevant for this test
                return new ByteArrayOutputStream();
            }
        };

        // Verify the default value (as defined in AbstractSocketAppender)
        Duration defaultDelay = appender.getEventDelayLimit();
        assertNotNull("Default eventDelayLimit should not be null", defaultDelay);
        assertEquals("Default eventDelayLimit should be 0 ms",
                Duration.buildByMilliseconds(0), defaultDelay);

        // Set a custom Duration and verify the getter returns the same instance
        Duration customDelay = Duration.buildByMilliseconds(5_000);
        appender.setEventDelayLimit(customDelay);
        assertSame("Getter should return the Duration set via setter",
                customDelay, appender.getEventDelayLimit());
    }
}
