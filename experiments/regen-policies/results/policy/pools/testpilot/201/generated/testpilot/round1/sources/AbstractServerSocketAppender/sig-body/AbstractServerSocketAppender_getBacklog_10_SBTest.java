package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.ServerSocket;

/**
 * Test for {@link AbstractServerSocketAppender#getBacklog()}.
 */
public class AbstractServerSocketAppender_getBacklog_10_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractServerSocketAppender}
     * that provides no‑op implementations of the abstract methods.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected void stopServer() {
            // no‑op for testing
        }

        @Override
        protected ServerSocket getServerSocket() {
            // not needed for this test
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testGetBacklog() {
        TestAppender appender = new TestAppender();

        // set a known backlog value
        int expectedBacklog = 123;
        appender.setBacklog(expectedBacklog);

        // verify that getBacklog returns the value that was set
        assertEquals("The backlog value returned by getBacklog() should match the value set via setBacklog().",
                expectedBacklog, appender.getBacklog());
    }
}
