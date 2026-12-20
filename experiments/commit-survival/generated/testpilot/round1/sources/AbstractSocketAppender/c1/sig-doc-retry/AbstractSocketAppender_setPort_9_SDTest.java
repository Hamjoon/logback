package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for {@link AbstractSocketAppender#setPort(int)}.
 *
 * <p>This test uses the concrete {@link SocketAppender} implementation,
 * which already provides the required abstract method implementations.
 * The {@code getPort()} method is public, allowing us to verify the
 * internal state without resorting to reflection.</p>
 */
public class AbstractSocketAppender_setPort_9_SDTest {

    @Test
    public void testSetPort() {
        // Use the concrete SocketAppender to avoid having to implement
        // abstract members of AbstractSocketAppender.
        SocketAppender<Object> appender = new SocketAppender<>();

        // Verify default port (should be 0 as per Logback's default)
        assertEquals("Default port should be 0", 0, appender.getPort());

        // Set a valid positive port and verify the internal state is updated.
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("Port should be updated to the value passed to setPort()", expectedPort,
                appender.getPort());

        // Setting another valid port should overwrite the previous value.
        int anotherPort = 54321;
        appender.setPort(anotherPort);
        assertEquals("Port should reflect the most recent setPort() call", anotherPort,
                appender.getPort());
    }
}
