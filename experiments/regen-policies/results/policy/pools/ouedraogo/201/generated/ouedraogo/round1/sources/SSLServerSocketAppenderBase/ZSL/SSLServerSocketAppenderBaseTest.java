package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.PreSerializationTransformer;


import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Before;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;
import java.io.IOException;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBaseTest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * that satisfies the abstract contract of {@link AbstractServerSocketAppender}.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<String> {

        // expose the protected factory for assertions
        ServerSocketFactory exposedFactory() {
            return super.getServerSocketFactory();
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for testing
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // not needed for current tests
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(java.net.ServerSocket socket) {
            return null; // not needed for current tests
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                        java.util.concurrent.Executor executor) {
            return null; // not needed for current tests
        }
    }

    /**
     * SSLConfiguration that deliberately throws an exception when a context
     * is requested. Used to verify error handling in {@link SSLServerSocketAppenderBase#start()}.
     */
    private static class ThrowingSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object component) throws Exception {
            throw new Exception("forced failure for testing");
        }

        // use a default (empty) parameters object – it will never be consulted
        @Override
        public SSLParametersConfiguration getParameters() {
            return new SSLParametersConfiguration();
        }
    }

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
        // the base class expects a Context; a plain Context implementation is sufficient
        appender.setContext(new ch.qos.logback.core.ContextBase());
    }

    @Test
    public void getSslReturnsDefaultConfigurationWhenNoneSet() {
        // No SSL configuration has been supplied yet.
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("Default SSLConfiguration should never be null", cfg);
        // The returned instance should be of type SSLConfiguration (concrete class)
        assertTrue("Returned object must be an SSLConfiguration", cfg instanceof SSLConfiguration);
    }

    @Test
    public void setAndGetSslPreservesInstance() {
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame("Getter should return the exact instance that was set", custom, appender.getSsl());
    }

    @Test
    public void startInitialisesSocketFactoryWhenSslConfigurationIsValid() throws IOException {
        // Use the default SSLConfiguration – it can create a real SSLContext.
        SSLConfiguration cfg = new SSLConfiguration();
        // Ensure the parameters object is non‑null (the default constructor does this)
        cfg.setParameters(new SSLParametersConfiguration());
        // Provide a real SSLContext (TLS) that can be initialised with default trust material.
        SSLContext ctx;
        try {
            ctx = SSLContext.getInstance("TLS");
            ctx.init(null, null, null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to create a default SSLContext for the test", e);
        }

        // Override the createContext method via an anonymous subclass to return our prepared context.
        SSLConfiguration delegatingCfg = new SSLConfiguration() {
            @Override
            public SSLContext createContext(Object component) {
                return ctx;
            }
        };
        delegatingCfg.setParameters(new SSLParametersConfiguration());

        appender.setSsl(delegatingCfg);

        // Before start the factory must be null.
        assertNull("Factory should be null before start()", appender.exposedFactory());

        // Invoke start – this should succeed and initialise the factory.
        appender.start();

        assertTrue("Appender should be marked as started", appender.isStarted());

        ServerSocketFactory factory = appender.exposedFactory();
        assertNotNull("Factory must be created after successful start", factory);
        assertTrue("Factory should be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);
    }

    @Test
    public void startHandlesExceptionFromSslConfigurationGracefully() {
        // Supply a configuration that throws an exception during context creation.
        ThrowingSSLConfiguration badCfg = new ThrowingSSLConfiguration();
        appender.setSsl(badCfg);

        // Attempt to start – the exception is caught inside the start method.
        appender.start();

        // Because the exception occurs before calling super.start(),
        // the appender must not be marked as started.
        assertFalse("Appender must not be started when SSL configuration fails", appender.isStarted());

        // The error should have been recorded in the status manager.
        // ContextBase stores statuses; we can inspect them via getStatusManager().
        // The exact type of Status is not important – we just verify that at least one
        // error status exists.
        boolean errorFound = false;
        for (Object statusObj : appender.getStatusManager().getCopyOfStatusList()) {
            if (statusObj instanceof ch.qos.logback.core.status.ErrorStatus) {
                errorFound = true;
                break;
            }
        }
        assertTrue("An error status should have been added when SSL setup fails", errorFound);
    }
}
