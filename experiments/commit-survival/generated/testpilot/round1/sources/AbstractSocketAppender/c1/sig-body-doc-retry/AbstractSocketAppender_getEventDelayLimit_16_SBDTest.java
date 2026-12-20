package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getEventDelayLimit_16_SBDTest {

    /**
     * Use the concrete {@link SocketAppender} (which extends {@link AbstractSocketAppender})
     * so we do not have to implement the many abstract methods of {@code AbstractSocketAppender}
     * ourselves.
     */
    @Test
    public void testGetEventDelayLimit() throws Exception {
        // SocketAppender is a concrete subclass of AbstractSocketAppender
        SocketAppender appender = new SocketAppender();

        // The default value should be non‑null (Logback initialises it to Duration.ZERO)
        Duration defaultDelay = appender.getEventDelayLimit();
        assertNotNull("Default eventDelayLimit must not be null", defaultDelay);

        // Create a custom Duration and inject it via reflection (the field is private)
        Duration customDelay = Duration.valueOf("10 seconds");
        Field field = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        field.setAccessible(true);
        field.set(appender, customDelay);

        // Verify that the getter returns the value we set
        Duration retrieved = appender.getEventDelayLimit();
        assertSame("Getter should return the exact instance set via reflection", customDelay, retrieved);
        assertEquals("Getter should return a Duration equal to the one set", customDelay, retrieved);
    }
}
