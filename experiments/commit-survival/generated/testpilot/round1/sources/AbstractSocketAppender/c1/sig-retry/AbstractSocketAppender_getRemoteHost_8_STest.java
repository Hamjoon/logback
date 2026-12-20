package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractSocketAppender#getRemoteHost()}.
 */
public class AbstractSocketAppender_getRemoteHost_8_STest {

    @Test
    public void testGetRemoteHost() {
        // Use the concrete SocketAppender instead of creating a minimal subclass.
        // This avoids having to implement the abstract methods of AbstractSocketAppender.
        SocketAppender<Object> appender = new SocketAppender<>();

        // By default Logback uses "localhost" as the remote host.
        assertEquals("localhost", appender.getRemoteHost());

        // Change the remote host and verify the getter reflects the new value.
        String customHost = "my.custom.host.example.com";
        appender.setRemoteHost(customHost);
        assertEquals(customHost, appender.getRemoteHost());
    }
}
