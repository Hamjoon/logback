package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.net.InetAddress;
import java.net.SocketAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * exercise the {@code setReconnectionDelay} method.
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
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public SocketAddress getRemoteSocketAddress() {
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

        @Override
        public String getRemoteAddressString() {
            return null;
        }

        /**
         * In the current Logback API {@code getPST()} is an abstract method that returns the
         * {@link Encoder} used by the appender. For the purpose of this test we can simply
         * return {@code null}.
         */
        @Override
        public Encoder<Object> getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for the purpose of this test.
        }

        @Override
        public void start() {
            // No‑op for the purpose of this test.
        }

        @Override
        public void stop() {
            // No‑op for the purpose of this test.
        }
    }

    @Test
    public void testSetReconnectionDelay() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default reconnection delay (30 seconds as per Logback's default)
        Duration defaultDelay = appender.getReconnectionDelay();
        assertNotNull("Default reconnection delay should not be null", defaultDelay);
        assertEquals("Default reconnection delay should be 30 seconds",
                Duration.valueOf("30 seconds"), defaultDelay);

        // Set a positive reconnection delay and verify it is stored correctly
        Duration fiveSeconds = Duration.valueOf("5 seconds");
        appender.setReconnectionDelay(fiveSeconds);
        assertEquals("Reconnection delay should be updated to 5 seconds",
                fiveSeconds, appender.getReconnectionDelay());

        // Setting the delay to zero should be accepted (disables reconnection)
        Duration zeroSeconds = Duration.valueOf("0 seconds");
        appender.setReconnectionDelay(zeroSeconds);
        assertEquals("Reconnection delay should be updated to zero seconds",
                zeroSeconds, appender.getReconnectionDelay());
    }
}
