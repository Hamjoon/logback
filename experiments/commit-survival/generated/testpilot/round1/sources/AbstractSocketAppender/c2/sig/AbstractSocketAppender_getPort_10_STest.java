package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#getPort()}.
 */
public class AbstractSocketAppender_getPort_10_STest {

    @Test
    public void testGetPort() {
        // Create a partial mock that calls real methods for getPort()/setPort()
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = Mockito.mock(
                AbstractSocketAppender.class,
                Mockito.CALLS_REAL_METHODS);

        // By default the port should be 0 (unset)
        assertEquals("Default port should be 0", 0, appender.getPort());

        // Set a specific port and verify that getPort() returns the same value
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("Port after setPort() should match the value provided", expectedPort, appender.getPort());
    }
}
