package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link AbstractServerSocketAppender#getBacklog()}.
 */
public class AbstractServerSocketAppender_getBacklog_10_STest {

    @Test
    public void testGetBacklog() {
        // Create a mock of the abstract class that calls real methods for concrete implementations.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Set a specific backlog value using the public setter.
        int expectedBacklog = 42;
        appender.setBacklog(expectedBacklog);

        // Verify that the getter returns the same value that was set.
        assertEquals("The backlog returned by getBacklog() should match the value set via setBacklog().",
                expectedBacklog, appender.getBacklog());
    }
}
