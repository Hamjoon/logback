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
        // Create a real‑method mock of the abstract class so that we can invoke
        // the concrete setter/getter without needing a concrete subclass.
        AbstractServerSocketAppender<?> appender =
                Mockito.mock(AbstractServerSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Define a backlog value, set it and verify that the getter returns the same value.
        int expectedBacklog = 42;
        appender.setBacklog(expectedBacklog);

        assertEquals("The backlog returned by getBacklog() should match the value set via setBacklog().",
                     expectedBacklog, appender.getBacklog());
    }
}
