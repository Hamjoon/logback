package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.protocol.ProtocolSocketTransport;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise the {@code setEventDelayLimit} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        /**
         * {@link AbstractSocketAppender} requires a concrete {@code ProtocolSocketTransport}
         * implementation. For the purpose of this test we simply return {@code null}.
         */
        @Override
        protected ProtocolSocketTransport<Object> getPST() {
            return null;
        }

        /**
         * Called for local (non‑remote) appending – not needed for this test.
         */
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        /**
         * Called for remote appending – not needed for this test.
         */
        @Override
        protected void appendRemote(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testSetEventDelayLimit() {
        TestSocketAppender appender = new TestSocketAppender();

        // Build a Duration of 1234 milliseconds using the public constructor
        Duration duration = new Duration(1234L, TimeUnit.MILLISECONDS);

        // Apply the duration via the setter under test
        appender.setEventDelayLimit(duration);

        // Verify that the getter returns the same instance
        assertEquals("Getter should return the Duration that was set",
                duration, appender.getEventDelayLimit());

        // Verify the numeric value is correctly stored
        assertEquals("Stored milliseconds should match the supplied value",
                1234L, appender.getEventDelayLimit().getMilliseconds());
    }
}
