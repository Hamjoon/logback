package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setBacklog_11_SBDTest {

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} that exposes the
     * protected {@code backlog} field via a public getter. All abstract methods are
     * implemented with minimal stubs because the test only concerns the
     * {@code setBacklog(int)} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for this test
        }

        @Override
        public void start() {
            // No‑op for this test
        }

        @Override
        public void stop() {
            // No‑op for this test
        }

        @Override
        protected void startServer() {
            // No‑op for this test
        }

        @Override
        protected void stopServer() {
            // No‑op for this test
        }

        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            return null;
        }

        /** Exposes the protected {@code backlog} field for verification. */
        public int getBacklog() {
            return this.backlog;
        }
    }

    @Test
    public void testSetBacklog() {
        TestAppender appender = new TestAppender();

        // Verify the default backlog (implementation‑specific, usually 0)
        int defaultBacklog = appender.getBacklog();
        assertTrue("Default backlog should be non‑negative", defaultBacklog >= 0);

        // Set a specific backlog value and verify it is stored correctly
        int expectedBacklog = 42;
        appender.setBacklog(expectedBacklog);
        assertEquals("Backlog should be updated to the value passed to setBacklog",
                     expectedBacklog, appender.getBacklog());

        // Change the backlog again to ensure the setter works repeatedly
        expectedBacklog = 7;
        appender.setBacklog(expectedBacklog);
        assertEquals("Backlog should reflect the most recent setBacklog call",
                     expectedBacklog, appender.getBacklog());
    }
}
