package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getBacklog_10_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for testing the {@code getBacklog()} method.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // No‑op for test
        }

        @Override
        protected void stopServer() {
            // No‑op for test
        }

        @Override
        protected String getRemoteHost() {
            return null;
        }

        @Override
        protected int getRemotePort() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }
    }

    @Test
    public void testGetBacklog() {
        // Verify the default backlog value (as defined by the implementation)
        TestServerSocketAppender defaultAppender = new TestServerSocketAppender();
        int defaultBacklog = defaultAppender.getBacklog();
        // The default in Logback is 0; adjust the assertion if the implementation changes.
        assertEquals(0, defaultBacklog);

        // Set a specific backlog and verify that the getter returns the same value.
        TestServerSocketAppender appender = new TestServerSocketAppender();
        int expectedBacklog = 123;
        appender.setBacklog(expectedBacklog);
        assertEquals(expectedBacklog, appender.getBacklog());
    }
}
