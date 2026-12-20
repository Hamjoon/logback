package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} that
     * satisfies all abstract contracts and exposes the {@code eventDelayLimit}
     * field via reflection.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        // -----------------------------------------------------------------
        // AbstractSocketAppender contract – dummy implementations
        // -----------------------------------------------------------------
        // The current Logback version defines a single abstract method
        // {@code getPST()}.  If the API evolves and adds more abstract
        // methods, they can be stubbed out here in the same fashion.
        @Override
        public String getPST() {
            return null;
        }

        // -----------------------------------------------------------------
        // Helper to expose the private {@code eventDelayLimit} field
        // -----------------------------------------------------------------
        public Duration getEventDelayLimit() {
            try {
                Field f = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
                f.setAccessible(true);
                return (Duration) f.get(this);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testSetEventDelayLimit() {
        // Arrange: create the concrete appender
        TestSocketAppender appender = new TestSocketAppender();

        // The default value should be non‑null (Logback initializes it to Duration.ZERO)
        assertNotNull("Default eventDelayLimit must not be null", appender.getEventDelayLimit());

        // Act: set a new delay limit
        Duration newDelay = new Duration();
        newDelay.setDuration(5, TimeUnit.SECONDS);   // equivalent to “5 seconds”
        appender.setEventDelayLimit(newDelay);

        // Assert: the internal field reflects the value we set
        assertEquals("eventDelayLimit should be updated to the value passed to setEventDelayLimit",
                newDelay, appender.getEventDelayLimit());
    }
}
