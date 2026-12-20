package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;

/**
 * Tests for {@link AbstractServerSocketAppender#getBacklog()}.
 */
public class AbstractServerSocketAppender_getBacklog_10_STest {

    /**
     * Concrete minimal implementation of {@link AbstractServerSocketAppender}
     * required for testing the protected {@code backlog} handling.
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
        protected String getRemoteHost(Object eventObject) {
            return null;
        }

        @Override
        protected int getRemotePort(Object eventObject) {
            return 0;
        }

        @Override
        protected InetAddress getRemoteAddress(Object eventObject) {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }

        /**
         * The {@code getPST()} method is abstract in {@link AbstractServerSocketAppender}
         * (it returns the {@link PatternLayout} used by the appender).  For the purpose
         * of this test we simply return {@code null}.
         */
        @Override
        protected PatternLayout getPST() {
            return null;
        }
    }

    @Test
    public void testGetBacklog() {
        TestServerSocketAppender appender = new TestServerSocketAppender();

        // Verify the default backlog (as defined in AbstractServerSocketAppender)
        int defaultBacklog = appender.getBacklog();
        assertEquals("Default backlog should be 0", 0, defaultBacklog);

        // Change the backlog and verify the getter reflects the new value
        int newBacklog = 123;
        appender.setBacklog(newBacklog);
        assertEquals("Backlog should reflect the value set via setBacklog()", newBacklog, appender.getBacklog());
    }
}
