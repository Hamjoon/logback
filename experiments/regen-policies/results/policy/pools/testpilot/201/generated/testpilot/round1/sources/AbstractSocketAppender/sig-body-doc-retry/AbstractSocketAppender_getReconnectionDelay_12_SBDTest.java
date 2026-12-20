package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_SBDTest {

    @Test
    public void testGetReconnectionDelay() {
        // Create a minimal concrete subclass of the abstract class
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected PeerSocketAddress getPST() {
                // no‑op for testing – returning null is acceptable for this test
                return null;
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }
        };

        // Define a specific reconnection delay
        Duration expected = Duration.buildByMilliseconds(12345L);
        appender.setReconnectionDelay(expected);

        // Verify that the getter returns the same value that was set
        Duration actual = appender.getReconnectionDelay();
        assertEquals(
                "The reconnection delay returned by getReconnectionDelay() should match the value set via setReconnectionDelay()",
                expected,
                actual);
    }
}
