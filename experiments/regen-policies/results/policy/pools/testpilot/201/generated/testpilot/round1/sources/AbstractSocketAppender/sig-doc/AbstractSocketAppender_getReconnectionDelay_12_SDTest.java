package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_SDTest {

    /**
     * Minimal concrete implementation of AbstractSocketAppender required for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0;
        }

        @Override
        protected java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }
    }

    @Test
    public void testGetReconnectionDelay() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default reconnection delay (30 seconds as defined in AbstractSocketAppender)
        Duration defaultDelay = appender.getReconnectionDelay();
        assertNotNull("Default reconnection delay should not be null", defaultDelay);
        assertEquals("Default reconnection delay should be 30 seconds",
                Duration.buildDuration("30 seconds"), defaultDelay);

        // Change the reconnection delay and verify the getter reflects the new value
        Duration newDelay = Duration.buildDuration("5 seconds");
        appender.setReconnectionDelay(newDelay);
        assertEquals("Reconnection delay should reflect the value set via setter",
                newDelay, appender.getReconnectionDelay());
    }
}
