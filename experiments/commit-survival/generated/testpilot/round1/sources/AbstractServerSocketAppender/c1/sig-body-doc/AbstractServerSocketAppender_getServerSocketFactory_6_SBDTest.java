package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ServerSocketFactory;

/**
 * Tests for {@link AbstractServerSocketAppender#getServerSocketFactory()}.
 */
public class AbstractServerSocketAppender_getServerSocketFactory_6_SBDTest {

    /**
     * Verifies that the protected {@code getServerSocketFactory()} method returns the
     * default {@link ServerSocketFactory} instance.
     */
    @Test
    public void testGetServerSocketFactory() throws Exception {
        // Arrange – create a concrete subclass that exposes the protected method.
        TestAppender appender = new TestAppender();

        // Act – invoke the method under test.
        ServerSocketFactory factoryFromAppender = appender.callGetServerSocketFactory();
        ServerSocketFactory factoryFromDefault = ServerSocketFactory.getDefault();

        // Assert – the returned factory must be non‑null and must be the default instance.
        assertNotNull("Factory returned by appender must not be null", factoryFromAppender);
        assertSame("Factory must be the default ServerSocketFactory",
                factoryFromDefault, factoryFromAppender);
    }

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that simply forwards the protected {@code getServerSocketFactory()} method.
     *
     * @param <E> the type of logging event (Object is sufficient for the test)
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        /**
         * Exposes the protected {@code getServerSocketFactory()} method for testing.
         *
         * @return the {@link ServerSocketFactory} used by the appender
         * @throws Exception if the underlying method throws
         */
        public ServerSocketFactory callGetServerSocketFactory() throws Exception {
            return super.getServerSocketFactory();
        }

        // ---------------------------------------------------------------------
        // AbstractServerSocketAppender requires a concrete implementation of
        // getRemoteHost(E). For the purpose of this test the method can return
        // null because it is never invoked.
        // ---------------------------------------------------------------------
        @Override
        protected String getRemoteHost(Object eventObject) {
            return null;
        }

        // The start/stop lifecycle methods are already implemented in
        // AppenderBase, but we override them to keep the subclass simple.
        @Override
        public void start() {
            // No‑op for test
        }

        @Override
        public void stop() {
            // No‑op for test
        }
    }
}
