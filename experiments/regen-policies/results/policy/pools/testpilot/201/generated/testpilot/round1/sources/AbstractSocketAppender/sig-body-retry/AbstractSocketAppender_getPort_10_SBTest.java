package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SBTest {

    @Test
    public void testGetPort() {
        // Use the concrete SocketAppender (a concrete subclass of AbstractSocketAppender)
        // to avoid having to implement any abstract methods ourselves.
        SocketAppender appender = new SocketAppender();

        // By default the port field is 0 (its Java default value).
        assertEquals("Default port should be 0", 0, appender.getPort());

        // Set a specific port and verify that getPort returns the same value.
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("Port should match the value set via setPort()", expectedPort, appender.getPort());
    }
}
