package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} that
     * exposes the protected {@code reconnectionDelay} field via a public getter.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        // expose the protected field for verification
        public Duration getReconnectionDelay() {
            return reconnectionDelay;
        }

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0;
        }

        @Override
        protected InetAddress getRemoteAddress() {
            return null;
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
        TestAppender appender = new TestAppender();

        // 1. Verify the default reconnection delay is 30 seconds
        Duration defaultDelay = Duration.buildDuration("30 seconds");
        assertEquals("Default reconnectionDelay should be 30 seconds", defaultDelay, appender.getReconnectionDelay());

        // 2. Set a positive reconnection delay and verify the field is updated
        Duration fiveSeconds = Duration.buildDuration("5 seconds");
        appender.setReconnectionDelay(fiveSeconds);
        assertEquals("ReconnectionDelay should be updated to 5 seconds", fiveSeconds, appender.getReconnectionDelay());

        // 3. Set the delay to zero – this should be accepted (turns off reconnection)
        Duration zero = Duration.buildDuration("0 seconds");
        appender.setReconnectionDelay(zero);
        assertEquals("ReconnectionDelay should be updated to zero", zero, appender.getReconnectionDelay());

        // 4. Setting a null Duration should be ignored (field stays unchanged)
        Duration beforeNull = appender.getReconnectionDelay();
        appender.setReconnectionDelay(null);
        assertSame("ReconnectionDelay should remain unchanged when null is passed", beforeNull, appender.getReconnectionDelay());
    }
}
