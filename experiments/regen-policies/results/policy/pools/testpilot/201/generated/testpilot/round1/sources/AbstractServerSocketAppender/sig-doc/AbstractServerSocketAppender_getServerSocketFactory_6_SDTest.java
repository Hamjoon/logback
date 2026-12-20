package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getServerSocketFactory_6_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that simply returns dummy values for the abstract methods.
     */
    private static class DummyAppender extends AbstractServerSocketAppender<Object> {
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op – we are not testing actual logging
        }

        /** Expose the protected method for the test. */
        public ServerSocketFactory exposeGetServerSocketFactory() throws Exception {
            return super.getServerSocketFactory();
        }
    }

    /**
     * Same as {@link DummyAppender} but overrides {@code getServerSocketFactory()}
     * to return a Mockito mock.
     */
    private static class OverriddenAppender extends DummyAppender {
        private final ServerSocketFactory mockFactory = Mockito.mock(ServerSocketFactory.class);

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            return mockFactory;
        }

        /** Expose the overridden method for the test. */
        public ServerSocketFactory exposeOverriddenFactory() throws Exception {
            return super.getServerSocketFactory();
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        // 1. Verify the default implementation returns the JDK default factory.
        DummyAppender defaultAppender = new DummyAppender();
        ServerSocketFactory defaultFactory = defaultAppender.exposeGetServerSocketFactory();
        assertNotNull("Default factory must not be null", defaultFactory);
        assertSame("Should be the JDK default ServerSocketFactory",
                ServerSocketFactory.getDefault(),
                defaultFactory);

        // 2. Verify that a subclass can override the factory and that the overridden
        //    instance is the one returned.
        OverriddenAppender overriddenAppender = new OverriddenAppender();
        ServerSocketFactory overriddenFactory = overriddenAppender.exposeOverriddenFactory();
        assertNotNull("Overridden factory must not be null", overriddenFactory);
        // The returned instance must be the mock we created.
        assertTrue("Returned factory should be a Mockito mock",
                Mockito.mockingDetails(overriddenFactory).isMock());
    }
}
