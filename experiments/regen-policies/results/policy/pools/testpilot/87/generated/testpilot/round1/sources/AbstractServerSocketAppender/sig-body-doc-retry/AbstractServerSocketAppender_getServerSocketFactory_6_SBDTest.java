package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import javax.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getServerSocketFactory_6_SBDTest {

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} that provides the
     * minimal implementation required for instantiation.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually log anything.
        }

        @Override
        public void start() {
            // No‑op: we only need the object to exist.
        }

        @Override
        public void stop() {
            // No‑op.
        }

        /**
         * {@code AbstractServerSocketAppender} declares an abstract {@code getPST()}
         * method.  For the purpose of this test a dummy implementation that returns
         * {@code null} is sufficient because the method is not exercised.
         */
        @Override
        protected ServerSocketFactory getPST() {
            return null;
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        TestAppender appender = new TestAppender();

        // The method under test is protected, but the test class resides in the same
        // package, so it is directly accessible.
        ServerSocketFactory factory = appender.getServerSocketFactory();

        // Verify that a non‑null factory is returned and that it is the default one.
        assertNotNull("Factory should not be null", factory);
        assertSame("Factory should be the default ServerSocketFactory",
                ServerSocketFactory.getDefault(),
                factory);
    }
}
