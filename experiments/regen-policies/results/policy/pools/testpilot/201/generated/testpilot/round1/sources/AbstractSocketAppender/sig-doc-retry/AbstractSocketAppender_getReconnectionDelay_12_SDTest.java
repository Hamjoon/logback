package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} required for testing.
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
        public void append(Object eventObject) {
            // No‑op for test
        }

        /**
         * The abstract {@code getPST()} method is used internally by {@link AbstractSocketAppender}
         * for scheduling reconnection attempts. For the purpose of this unit test we can simply
         * return {@code null}.
         */
        @Override
        public ScheduledFuture<?> getPST() {
            return null;
        }
    }

    @Test
    public void testGetReconnectionDelay() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default reconnection delay (30 seconds as defined in AbstractSocketAppender)
        Duration defaultDelay = appender.getReconnectionDelay();
        assertNotNull("Default reconnection delay should not be null", defaultDelay);
        assertEquals("Default reconnection delay should be 30 seconds",
                Duration.valueOf("30 seconds"), defaultDelay);

        // Change the reconnection delay and verify the getter reflects the new value
        Duration newDelay = Duration.valueOf("5 seconds");
        appender.setReconnectionDelay(newDelay);
        assertEquals("Reconnection delay should reflect the value set via setter",
                newDelay, appender.getReconnectionDelay());
    }
}
