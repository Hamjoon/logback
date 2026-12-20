package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_SBDTest {

    /**
     * Concrete implementation of {@link AbstractSocketAppender} used only for testing
     * the {@code setReconnectionDelay} method.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }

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
    }

    @Test
    public void testSetReconnectionDelay() {
        TestAppender appender = new TestAppender();

        // 1. Verify the default reconnection delay (30 seconds as per Javadoc)
        Duration defaultDelay = appender.getReconnectionDelay();
        assertEquals("Default reconnection delay should be 30 seconds",
                Duration.buildFromMillis(30_000L), defaultDelay);

        // 2. Set a non‑zero delay and verify the field is updated
        Duration fiveSeconds = Duration.buildFromMillis(5_000L);
        appender.setReconnectionDelay(fiveSeconds);
        assertEquals("Reconnection delay should be updated to 5 seconds",
                fiveSeconds, appender.getReconnectionDelay());

        // 3. Set the delay to zero (disables reconnection) and verify
        Duration zero = Duration.buildFromMillis(0L);
        appender.setReconnectionDelay(zero);
        assertEquals("Reconnection delay should be set to zero",
                zero, appender.getReconnectionDelay());
    }
}
