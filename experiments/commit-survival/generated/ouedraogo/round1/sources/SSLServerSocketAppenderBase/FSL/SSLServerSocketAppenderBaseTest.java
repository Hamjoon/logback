package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.PreSerializationTransformer;


import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import java.net.ServerSocket;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBaseTest {

    /**
     * Minimal concrete implementation of the abstract {@link SSLServerSocketAppenderBase}
     * needed for testing the protected and public behaviour.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<String> {

        /** expose the protected {@code getServerSocketFactory()} for assertions */
        ServerSocketFactory exposeGetServerSocketFactory() {
            return super.getServerSocketFactory();
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for tests
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // not used in these tests
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return null; // not used in these tests
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                        Executor executor) {
            return null; // not used in these tests
        }
    }

    /**
     * SSLConfiguration that deliberately throws an exception when a context is requested.
     * Used to verify that {@code start()} swallows the exception and leaves the socket
     * factory unset.
     */
    private static class FailingSSLConfiguration extends SSLConfiguration {
        @Override
        public javax.net.ssl.SSLContext createContext(Object component) throws Exception {
            throw new RuntimeException("forced failure");
        }
    }

    @Test
    public void testGetSslReturnsDefaultWhenNotSet() {
        TestAppender appender = new TestAppender();
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("Default SSLConfiguration should be created", cfg);
        // calling again must return the same instance (lazy initialisation)
        assertSame("Subsequent calls should return the same instance", cfg, appender.getSsl());
    }

    @Test
    public void testSetAndGetSsl() {
        TestAppender appender = new TestAppender();
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame("Getter should return the instance that was set", custom, appender.getSsl());
    }

    @Test
    public void testStartInitialisesSocketFactoryWithDefaultSslConfiguration() {
        TestAppender appender = new TestAppender();

        // No explicit SSL configuration – the appender will create a default one.
        appender.start();

        ServerSocketFactory factory = appender.exposeGetServerSocketFactory();
        assertNotNull("SocketFactory must be initialised after start()", factory);
        assertTrue("Factory should be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);
    }

    @Test
    public void testStartUsesProvidedSslConfiguration() {
        TestAppender appender = new TestAppender();

        // Provide an explicit (but still functional) SSL configuration.
        SSLConfiguration explicit = new SSLConfiguration();
        // Ensure the parameters object is non‑null – the start() method will invoke
        // parameters.setContext(...). The default constructor of SSLParametersConfiguration
        // does that correctly.
        explicit.setParameters(new SSLParametersConfiguration());

        appender.setSsl(explicit);
        appender.start();

        ServerSocketFactory factory = appender.exposeGetServerSocketFactory();
        assertNotNull("Factory must be initialised when an explicit SSLConfiguration is supplied", factory);
        assertTrue(factory instanceof ConfigurableSSLServerSocketFactory);
    }

    @Test
    public void testStartHandlesSslConfigurationFailureGracefully() {
        TestAppender appender = new TestAppender();

        // Inject the configuration that throws during context creation.
        appender.setSsl(new FailingSSLConfiguration());
        appender.start();

        // Because the creation of the SSLContext failed, the socket factory should stay null.
        assertNull("When SSL context creation fails the socket factory must remain null",
                appender.exposeGetServerSocketFactory());
        // The appender should still be marked as started (the superclass start() is still called
        // after the exception handling).  This behaviour is verified indirectly by the fact that
        // no exception propagates out of start().
        assertTrue("Appender should be considered started even after a failed SSL init", appender.isStarted());
    }
}
