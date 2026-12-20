package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} used only for
     * exercising the {@code setEventDelayLimit} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing actual logging behaviour.
        }

        @Override
        protected ProtocolSocketTransport getPST() {
            // Not needed for this test – return a dummy value.
            return null;
        }
    }

    /** Helper to create a {@link Duration} expressed in milliseconds. */
    private static Duration durationOf(long millis) {
        Duration d = new Duration();
        d.setDuration(millis);
        d.setUnit(TimeUnit.MILLISECONDS);
        return d;
    }

    @Test
    public void testSetEventDelayLimit() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify default value is non‑null (should be zero milliseconds)
        assertNotNull("Default eventDelayLimit must not be null", appender.getEventDelayLimit());

        // Set a positive delay and verify it is stored correctly
        Duration positiveDelay = durationOf(500); // 500 ms
        appender.setEventDelayLimit(positiveDelay);
        assertSame("The stored eventDelayLimit should be the same instance that was set",
                positiveDelay, appender.getEventDelayLimit());

        // Set zero delay and verify
        Duration zeroDelay = durationOf(0);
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
