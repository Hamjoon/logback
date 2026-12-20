package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_STest {

    // Minimal concrete subclass of the abstract class for testing purposes.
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
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the reconnection‑delay logic.
        }
    }

    @Test
    public void testGetReconnectionDelay() {
        TestSocketAppender appender = new TestSocketAppender();

        // 1. Verify the default reconnection delay (30 seconds as defined in the source).
        Duration expectedDefault = Duration.buildDuration("30 seconds");
        assertEquals("Default reconnection delay should be 30 seconds",
                expectedDefault, appender.getReconnectionDelay());

        // 2. Change the reconnection delay and verify the getter reflects the new value.
        Duration newDelay = Duration.buildDuration("5 seconds");
        appender.setReconnectionDelay(newDelay);
        assertEquals("Reconnection delay should be updated to the new value",
                newDelay, appender.getReconnectionDelay());
    }
}
