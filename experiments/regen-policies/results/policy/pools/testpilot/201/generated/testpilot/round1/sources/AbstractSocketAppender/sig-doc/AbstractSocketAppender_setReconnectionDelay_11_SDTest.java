package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and invoke the {@code setReconnectionDelay} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0; // dummy port, not used in this test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }

        @Override
        public void start() {
            // no‑op – not needed for this test
        }

        @Override
        public void stop() {
            // no‑op – not needed for this test
        }
    }

    @Test
    public void testSetReconnectionDelay() {
        TestSocketAppender appender = new TestSocketAppender();

        // 1. Verify the default reconnection delay (30 seconds as defined by the class)
        Duration defaultDelay = appender.getReconnectionDelay();
        assertEquals("Default reconnection delay should be 30 seconds",
                Duration.buildDuration("30 seconds"), defaultDelay);

        // 2. Change the delay to a non‑zero value and verify the setter works
        Duration fiveSeconds = Duration.buildDuration("5 seconds");
        appender.setReconnectionDelay(fiveSeconds);
        assertEquals("Reconnection delay should be updated to 5 seconds",
                fiveSeconds, appender.getReconnectionDelay());

        // 3. Set the delay to zero (reconnection disabled) and verify
        Duration zero = Duration.buildDuration("0 seconds");
        appender.setReconnectionDelay(zero);
        assertEquals("Reconnection delay should be updated to zero",
                zero, appender.getReconnectionDelay());
    }
}
