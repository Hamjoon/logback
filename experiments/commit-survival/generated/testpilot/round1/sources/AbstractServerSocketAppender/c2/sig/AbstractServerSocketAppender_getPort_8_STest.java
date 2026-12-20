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
public class AbstractServerSocketAppender_getPort_8_STest {

    @Test
    public void testGetPort() {
        // Create a real‑method mock of the abstract class so that concrete methods
        // (including getPort / setPort) are executed while abstract methods are stubbed.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<String> appender =
                (AbstractServerSocketAppender<String>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // By default the port should be 0 (the value used by Logback when not configured).
        assertEquals("Default port should be 0", 0, appender.getPort());

        // Set a specific port and verify that getPort returns the same value.
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("Port after setPort should match the value provided", expectedPort, appender.getPort());
    }
}
