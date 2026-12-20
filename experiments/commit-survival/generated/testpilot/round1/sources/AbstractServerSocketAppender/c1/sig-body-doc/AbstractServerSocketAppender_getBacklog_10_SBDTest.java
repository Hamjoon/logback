package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractServerSocketAppender#getBacklog()}.
 */
public class AbstractServerSocketAppender_getBacklog_10_SBDTest {

    @Test
    public void testGetBacklog() {
        // Create a mock that delegates to real methods for the abstract class.
        AbstractServerSocketAppender<Object> appender =
                Mockito.mock(AbstractServerSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Define the backlog we want to test.
        int expectedBacklog = 128;

        // Use the public setter to assign the backlog.
        appender.setBacklog(expectedBacklog);

        // Retrieve the backlog via the getter under test.
        int actualBacklog = appender.getBacklog();

        // Verify that the getter returns the value that was set.
        assertEquals("Backlog should be the value set via setBacklog()", expectedBacklog, actualBacklog);
    }
}
