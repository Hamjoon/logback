package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import javax.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getServerSocketFactory_6_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code getServerSocketFactory()}
     * method for testing and provides the required {@code getPST()} implementation.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Simple identity transformer for the test.
            return new PreSerializationTransformer<Object>() {
                @Override
                public Object transform(Object event) {
                    return event;
                }
            };
        }

        /**
         * Public wrapper that simply delegates to the protected method in the
         * superclass.
         */
        public ServerSocketFactory exposeGetServerSocketFactory() throws Exception {
            return super.getServerSocketFactory();
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        TestAppender appender = new TestAppender();

        // Invoke the protected method via the public wrapper.
        ServerSocketFactory factory = appender.exposeGetServerSocketFactory();

        // Verify that a non‑null factory is returned and that it is the default one.
        assertNotNull("Factory should not be null", factory);
        assertSame("Factory should be the default ServerSocketFactory",
                ServerSocketFactory.getDefault(),
                factory);
    }
}
