package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_STest {

    @Test
    public void testGetReconnectionDelay() {
        // Use the concrete SocketAppender (a concrete subclass of AbstractSocketAppender)
        // to avoid having to implement the abstract methods ourselves.
        SocketAppender appender = new SocketAppender();

        // 1. Verify the default reconnection delay (30 seconds as defined in the source).
        Duration expectedDefault = Duration.valueOf("30 seconds");
        assertEquals("Default reconnection delay should be 30 seconds",
                expectedDefault, appender.getReconnectionDelay());

        // 2. Change the reconnection delay and verify the getter reflects the new value.
        Duration newDelay = Duration.valueOf("5 seconds");
        appender.setReconnectionDelay(newDelay);
        assertEquals("Reconnection delay should be updated to the new value",
                newDelay, appender.getReconnectionDelay());
    }
}
