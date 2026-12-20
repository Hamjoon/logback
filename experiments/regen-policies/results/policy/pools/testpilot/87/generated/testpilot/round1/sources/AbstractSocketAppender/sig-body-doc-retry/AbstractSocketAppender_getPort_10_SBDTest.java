package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SBDTest {

    @Test
    public void testGetPort() {
        // Use the concrete SocketAppender implementation instead of a custom subclass.
        SocketAppender<Object> appender = new SocketAppender<>();

        // Choose an arbitrary, non‑default port value.
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Verify that getPort returns the value that was set.
        assertEquals(
                "The port returned by getPort() should match the value set via setPort()",
                expectedPort,
                appender.getPort()
        );
    }
}
