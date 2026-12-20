package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link AbstractSocketAppender#getPort()}.
 */
public class AbstractSocketAppender_getPort_10_STest {

    @Test
    public void testGetPort() {
        // Create a mock of the abstract class that calls real methods for concrete implementations.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>)
                Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Set a known port value.
        int expectedPort = 54321;
        appender.setPort(expectedPort);

        // Verify that getPort returns the value that was set.
        int actualPort = appender.getPort();
        assertEquals("The port returned by getPort() should match the value set via setPort()", expectedPort, actualPort);
    }
}
