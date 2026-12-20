package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link AbstractServerSocketAppender#getBacklog()}.
 */
public class AbstractServerSocketAppender_getBacklog_10_SBTest {

    @Test
    public void testGetBacklog() {
        // Use the concrete ServerSocketAppender which already implements all
        // abstract methods of AbstractServerSocketAppender.
        ServerSocketAppender<Object> appender = new ServerSocketAppender<>();

        // set a known backlog value
        int expectedBacklog = 123;
        appender.setBacklog(expectedBacklog);

        // verify that getBacklog returns the value that was set
        assertEquals(
                "The backlog value returned by getBacklog() should match the value set via setBacklog().",
                expectedBacklog,
                appender.getBacklog()
        );
    }
}
