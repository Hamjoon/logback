package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test class for {@link AbstractSocketAppender#getPort()}.
 */
public class AbstractSocketAppender_getPort_10_STest {

    @Test
    public void testGetPort() {
        // Use the concrete SocketAppender (a subclass of AbstractSocketAppender)
        SocketAppender<ILoggingEvent> appender = new SocketAppender<>();

        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Act: retrieve the port via the method under test.
        int actualPort = appender.getPort();

        // Assert: the returned port must match the value that was set.
        assertEquals(
                "The port returned by getPort() should match the value set via setPort()",
                expectedPort,
                actualPort
        );
    }
}
