package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractServerSocketAppender#getPort()}.
 */
public class AbstractServerSocketAppender_getPort_8_SBTest {

    @Test
    public void testGetPort() {
        // Create a mock that calls real methods for concrete implementations.
        AbstractServerSocketAppender<Object> appender =
                Mockito.mock(AbstractServerSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Choose an arbitrary port number.
        int expectedPort = 54321;

        // Use the public setter (if present) to assign the port.
        // AbstractServerSocketAppender defines a public setPort(int) method.
        appender.setPort(expectedPort);

        // Verify that getPort returns the value that was set.
        assertEquals("The port returned by getPort() should match the value set via setPort()", 
                     expectedPort, appender.getPort());
    }
}
