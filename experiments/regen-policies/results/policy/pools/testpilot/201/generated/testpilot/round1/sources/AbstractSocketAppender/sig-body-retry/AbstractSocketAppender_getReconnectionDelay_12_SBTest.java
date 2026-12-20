package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

public class AbstractSocketAppender_getReconnectionDelay_12_SBTest {

    @Test
    public void testGetReconnectionDelay() {
        // Create a minimal concrete subclass of the abstract appender
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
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

            @Override
            protected PrintStream getPST() {
                // no‑op implementation required by the abstract class
                return null;
            }
        };

        // Define the expected reconnection delay
        Duration expected = Duration.valueOf("5 seconds");

        // Set the reconnection delay on the appender
        appender.setReconnectionDelay(expected);

        // Retrieve the reconnection delay via the getter
        Duration actual = appender.getReconnectionDelay();

        // Verify that the getter returns the value that was set
        assertEquals(
                "The reconnection delay returned by getReconnectionDelay() should match the value set via setReconnectionDelay()",
                expected,
                actual);
    }
}
