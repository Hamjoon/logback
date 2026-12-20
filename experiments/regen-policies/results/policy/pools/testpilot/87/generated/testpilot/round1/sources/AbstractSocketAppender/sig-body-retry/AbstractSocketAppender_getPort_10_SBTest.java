package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test that verifies the {@code getPort()} method of {@link AbstractSocketAppender}
 * (via its concrete subclass {@link SocketAppender}) returns the value previously
 * set with {@code setPort()}.
 */
public class AbstractSocketAppender_getPort_10_SBTest {

    @Test
    public void testGetPort() {
        // Use a concrete implementation of AbstractSocketAppender.
        SocketAppender<Object> appender = new SocketAppender<>();

        // Define the port we want to test.
        int expectedPort = 12345;

        // Use the public setter to assign the port.
        appender.setPort(expectedPort);

        // Verify that the getter returns the same value that was set.
        assertEquals(
                "The getPort() method should return the port set via setPort()",
                expectedPort,
                appender.getPort()
        );
    }
}
