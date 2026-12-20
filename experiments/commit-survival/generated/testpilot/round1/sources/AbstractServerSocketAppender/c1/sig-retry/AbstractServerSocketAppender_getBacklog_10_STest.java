package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@code getBacklog()} / {@code setBacklog(int)} methods that are defined in
 * {@link AbstractServerSocketAppender}.  The concrete {@link ServerSocketAppender}
 * class already provides implementations for all abstract members of the abstract
 * base class, so it can be instantiated directly for the purpose of this test.
 */
public class AbstractServerSocketAppender_getBacklog_10_STest {

    @Test
    public void testGetBacklog() {
        // Use the concrete ServerSocketAppender (which extends AbstractServerSocketAppender)
        ServerSocketAppender<Object> appender = new ServerSocketAppender<>();

        // By default the backlog should be 0 (the value Logback uses when the property is not set)
        assertEquals("Default backlog should be 0", 0, appender.getBacklog());

        // Change the backlog and verify that the getter returns the new value
        int newBacklog = 42;
        appender.setBacklog(newBacklog);
        assertEquals("Backlog should reflect the value set via setBacklog()", newBacklog, appender.getBacklog());
    }
}
