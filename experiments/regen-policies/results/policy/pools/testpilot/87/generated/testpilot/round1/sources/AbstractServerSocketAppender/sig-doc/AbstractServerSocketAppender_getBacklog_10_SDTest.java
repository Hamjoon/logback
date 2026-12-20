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
 * Tests for {@link AbstractServerSocketAppender#getBacklog()}.
 */
public class AbstractServerSocketAppender_getBacklog_10_SDTest {

    @Test
    public void testGetBacklog() {
        // Create a partial mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Configure a specific backlog value.
        int expectedBacklog = 42;
        appender.setBacklog(expectedBacklog);

        // Verify that getBacklog returns the value that was set.
        int actualBacklog = appender.getBacklog();
        assertEquals("The backlog returned by getBacklog() should match the value set via setBacklog()", 
                     expectedBacklog, actualBacklog);
    }
}
