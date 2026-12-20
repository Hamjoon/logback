package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test that verifies the {@code getPort()} / {@code setPort(int)} contract of
 * {@link AbstractSocketAppender}.  The test uses the concrete {@link SocketAppender}
 * implementation to avoid having to provide implementations for the abstract
 * methods of {@code AbstractSocketAppender}.
 */
public class AbstractSocketAppender_getPort_10_SDTest {

    @Test
    public void testGetPort() {
        // Use a concrete subclass of AbstractSocketAppender.
        SocketAppender<Object> appender = new SocketAppender<>();

        // By default the port is 0 (meaning “not set”).
        assertEquals(0, appender.getPort());

        // Set a specific port and verify that getPort returns the same value.
        int firstPort = 12345;
        appender.setPort(firstPort);
        assertEquals(firstPort, appender.getPort());

        // Change the port again and verify the new value is returned.
        int secondPort = 54321;
        appender.setPort(secondPort);
        assertEquals(secondPort, appender.getPort());
    }
}
