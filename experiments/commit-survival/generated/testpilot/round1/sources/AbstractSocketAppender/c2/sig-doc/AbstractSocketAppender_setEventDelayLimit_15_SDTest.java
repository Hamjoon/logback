package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise the {@code setEventDelayLimit} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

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
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected void appendRemote(Object eventObject) {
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
    }

    @Test
    public void testSetEventDelayLimit() {
        TestSocketAppender appender = new TestSocketAppender();

        // Build a Duration of 1234 milliseconds
        Duration duration = Duration.buildDuration("1234");

        // Apply the duration via the setter under test
        appender.setEventDelayLimit(duration);

        // Verify that the getter returns the same instance
        assertEquals("Getter should return the Duration that was set", duration, appender.getEventDelayLimit());

        // Verify the numeric value is correctly stored
        assertEquals("Stored milliseconds should match the supplied value",
                1234L, appender.getEventDelayLimit().getMilliseconds());
    }
}
