package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link AbstractServerSocketAppender#getBacklog()}.
 *
 * The original test failed because {@link AbstractServerSocketAppender} defines
 * an additional abstract method {@code getPST()} (the pre‑serialization transformer)
 * and the {@code start()} / {@code stop()} methods are not declared in the
 * superclass with the {@code @Override} annotation.  The dummy implementation
 * below satisfies all abstract contracts and removes the incorrect
 * {@code @Override} annotations.
 */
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

        /**
         * The abstract method required by {@link AbstractServerSocketAppender}
         * to provide a pre‑serialization transformer.  For the purpose of this
         * test we simply return {@code null}.
         */
        @Override
        protected PreSerializationTransformer<E> getPST() {
            return null;
        }

        // We deliberately do not annotate these with @Override because the
        // superclass does not declare them as abstract (they are concrete in
        // AppenderBase).  Overriding them allows us to avoid the real start/stop
        // logic that would try to open a socket.
        public void start() {
            this.started = true;
        }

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

        // Set a custom backlog value using the public setter.
        appender.setBacklog(42);
        assertEquals(42, appender.getBacklog());

        // Change the backlog again to ensure the getter reflects updates.
        appender.setBacklog(128);
        assertEquals(128, appender.getBacklog());
    }
}
