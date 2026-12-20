package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getServerSocketFactory_6_STest {

    /**
     * Concrete subclass that makes {@link AbstractServerSocketAppender} instantiable.
     * The only abstract method {@code startServer()} is implemented as a no‑op.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void startServer() throws Exception {
            // no‑op for testing
        }

        // The start/stop implementations from AppenderBase are sufficient;
        // we just expose them as public so the test can initialise the appender
        // if needed (not strictly required for this test).
        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. When no custom factory is set, the default factory should be returned.
        ServerSocketFactory defaultFactory = appender.getServerSocketFactory();
        assertNotNull("Default ServerSocketFactory must not be null", defaultFactory);
        assertEquals("Should return the JVM default ServerSocketFactory",
                ServerSocketFactory.getDefault(), defaultFactory);

        // 2. After setting a custom factory, the same instance must be returned.
        ServerSocketFactory mockFactory = Mockito.mock(ServerSocketFactory.class);
        appender.setServerSocketFactory(mockFactory);
        ServerSocketFactory returnedFactory = appender.getServerSocketFactory();
        assertSame("Custom ServerSocketFactory should be returned after being set",
                mockFactory, returnedFactory);
    }
}
