package ch.qos.logback.core.net;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.net.SocketAppender;

/**
 * Test for {@link AbstractSocketAppender#getPort()} using the concrete
 * {@link SocketAppender} implementation.  The concrete class already provides
 * implementations for all abstract members of {@code AbstractSocketAppender},
 * allowing us to focus solely on the {@code getPort}/{@code setPort} contract.
 */
public class AbstractSocketAppender_getPort_10_SBDTest {

    @Test
    public void testGetPort() {
        // Use the concrete SocketAppender (which extends AbstractSocketAppender)
        SocketAppender<ILoggingEvent> appender = new SocketAppender<>();

        // By default the port should be 0 (the default value in AbstractSocketAppender).
        assertEquals("Default port should be 0", 0, appender.getPort());

        // Set a specific port and verify that getPort returns the same value.
        int expectedPort = 8080;
        appender.setPort(expectedPort);
        assertEquals("Port after setPort should match the value provided",
                     expectedPort, appender.getPort());
    }
}
