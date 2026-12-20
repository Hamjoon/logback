package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SDTest {

    /**
     * Minimal concrete implementation of AbstractSocketAppender used only for
     * exercising the {@code setEventDelayLimit} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing actual logging behaviour.
        }
    }

    @Test
    public void testSetEventDelayLimit() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify default value is non‑null (should be zero milliseconds)
        assertNotNull("Default eventDelayLimit must not be null", appender.getEventDelayLimit());

        // Set a positive delay and verify it is stored correctly
        Duration positiveDelay = Duration.buildDuration("500"); // 500 ms
        appender.setEventDelayLimit(positiveDelay);
        assertSame("The stored eventDelayLimit should be the same instance that was set",
                positiveDelay, appender.getEventDelayLimit());

        // Set zero delay and verify
        Duration zeroDelay = Duration.buildDuration("0");
        appender.setEventDelayLimit(zeroDelay);
        assertEquals("Zero delay must be stored correctly", zeroDelay, appender.getEventDelayLimit());

        // Setting a null Duration should result in a NullPointerException
        try {
            appender.setEventDelayLimit(null);
            fail("Setting a null Duration should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
