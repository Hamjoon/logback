package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getBacklog_10_STest {

    /**
     * Concrete implementation of {@link AbstractServerSocketAppender} used only for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // No real server needed for this test.
        }

        @Override
        protected void stopServer() {
            // No real server needed for this test.
        }

        @Override
        protected void append(Object eventObject) {
            // No operation – this appender is only used to test the backlog getter/setter.
        }
    }

    @Test
    public void testGetBacklog() {
        TestAppender appender = new TestAppender();

        // By default the backlog should be 0 (the value used by Logback if not configured).
        assertEquals("Default backlog should be 0", 0, appender.getBacklog());

        // Change the backlog and verify that the getter returns the new value.
        int newBacklog = 42;
        appender.setBacklog(newBacklog);
        assertEquals("Backlog should reflect the value set via setBacklog()", newBacklog, appender.getBacklog());
    }
}
