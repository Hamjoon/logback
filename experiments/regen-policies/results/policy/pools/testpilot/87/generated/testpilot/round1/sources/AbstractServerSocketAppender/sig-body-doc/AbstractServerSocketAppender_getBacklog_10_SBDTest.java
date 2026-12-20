package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getBacklog_10_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for testing the {@code getBacklog()} method.
     */
    private static class DummyServerSocketAppender<E> extends AbstractServerSocketAppender<E> {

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
        protected void append(E eventObject) {
            // No‑op for test
        }

        @Override
        protected PreSerializationTransformer<E> getEncoder() {
            return null;
        }

        @Override
        public void start() {
            // Avoid invoking the superclass start logic that would try to open a socket.
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }
    }

    @Test
    public void testGetBacklog() {
        DummyServerSocketAppender<Object> appender = new DummyServerSocketAppender<>();

        // Verify default backlog (the default value in AbstractServerSocketAppender is 0)
        int defaultBacklog = appender.getBacklog();
        assertEquals(0, defaultBacklog);

        // Set a custom backlog value using the public setter (if present) or via reflection.
        // AbstractServerSocketAppender provides a public setter named setBacklog(int).
        appender.setBacklog(42);

        // The getter should now return the value we set.
        assertEquals(42, appender.getBacklog());

        // Change the backlog again to ensure the getter reflects updates.
        appender.setBacklog(128);
        assertEquals(128, appender.getBacklog());
    }
}
