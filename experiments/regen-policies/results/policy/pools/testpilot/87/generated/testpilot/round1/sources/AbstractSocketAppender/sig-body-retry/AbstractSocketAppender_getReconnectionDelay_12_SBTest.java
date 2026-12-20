package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_SBTest {

    @Test
    public void testGetReconnectionDelay() {
        // Create a minimal concrete subclass of the abstract class
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            // AbstractSocketAppender defines an abstract getPST() method.
            // For the purpose of this test we can safely return null.
            @Override
            protected java.io.OutputStream getPST() {
                return null;
            }
        };

        // Verify that the default reconnection delay is non‑null
        Duration defaultDelay = appender.getReconnectionDelay();
        assertNotNull("Default reconnection delay should not be null", defaultDelay);

        // Change the reconnection delay and verify the getter reflects the change
        Duration newDelay = Duration.valueOf("10 seconds");
        appender.setReconnectionDelay(newDelay);
        Duration retrievedDelay = appender.getReconnectionDelay();

        assertEquals("Reconnection delay should be the value that was set", newDelay, retrievedDelay);
    }
}
