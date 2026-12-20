package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} that
     * exposes the protected {@code eventDelayLimit} field via a public getter.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        // ---------------------------------------------------------------------
        // AbstractSocketAppender contract – dummy implementations
        // ---------------------------------------------------------------------

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public java.net.SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        public String getRemoteSocketAddressString() {
            return null;
        }

        @Override
        public String getRemoteHostString() {
            return null;
        }

        @Override
        public String getRemotePortString() {
            return null;
        }

        // ---------------------------------------------------------------------
        // Helper to expose the protected field
        // ---------------------------------------------------------------------

        public Duration getEventDelayLimit() {
            return this.eventDelayLimit;
        }
    }

    @Test
    public void testSetEventDelayLimit() {
        // Arrange: create the concrete appender
        TestSocketAppender appender = new TestSocketAppender();

        // The default value should be non‑null (Logback initializes it to Duration.ZERO)
        assertNotNull("Default eventDelayLimit must not be null", appender.getEventDelayLimit());

        // Act: set a new delay limit
        Duration newDelay = Duration.buildDuration("5 seconds");
        appender.setEventDelayLimit(newDelay);

        // Assert: the internal field reflects the value we set
        assertEquals("eventDelayLimit should be updated to the value passed to setEventDelayLimit",
                newDelay, appender.getEventDelayLimit());
    }
}
