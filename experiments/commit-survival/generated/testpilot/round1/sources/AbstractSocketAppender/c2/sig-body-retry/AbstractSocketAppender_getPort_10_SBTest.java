package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SBTest {

    @Test
    public void testGetPort() {
        // Use the concrete SocketAppender implementation instead of an anonymous subclass.
        // SocketAppender extends AbstractSocketAppender and provides concrete implementations
        // for all abstract members, allowing us to test the getPort / setPort logic directly.
        SocketAppender<Object> appender = new SocketAppender<>();

        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("getPort should return the port that was set", expectedPort, appender.getPort());
    }
}
