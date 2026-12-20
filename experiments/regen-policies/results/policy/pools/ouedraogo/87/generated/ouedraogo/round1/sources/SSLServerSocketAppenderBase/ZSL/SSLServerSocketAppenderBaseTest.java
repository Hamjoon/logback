package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.PreSerializationTransformer;


import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import java.security.SSLContext;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SSLServerSocketAppenderBase}.
 *
 * <p>
 * The class under test is abstract, therefore a minimal concrete implementation
 * {@link TestAppender} is provided inside the test file.  The implementation
 * supplies the required abstract methods with no‑op behaviour so that the
 * functionality of {@link SSLServerSocketAppenderBase} itself can be exercised.
 * </p>
 *
 * <p>
 * The tests verify:
 * <ul>
 *   <li>Default creation of {@link SSLConfiguration} via {@code getSsl()}.</li>
 *   <li>Correct handling of a user supplied {@code SSLConfiguration} via {@code setSsl()}.</li>
 *   <li>The {@code start()} life‑cycle method creates a {@link ConfigurableSSLServerSocketFactory}
 *       and marks the appender as started.</li>
 *   <li>The protected {@code getServerSocketFactory()} method returns the instance created
 *       by {@code start()}.</li>
 * </ul>
 * </p>
 */
public class SSLServerSocketAppenderBaseTest {

    /**
     * Minimal concrete subclass of {@link SSLServerSocketAppenderBase}.
     * The generic type parameter is {@code String} – the actual type is irrelevant for
     * the behaviour we are testing.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<String> {

        // expose the protected method for testing
        ServerSocketFactory exposedServerSocketFactory() {
            return super.getServerSocketFactory();
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for testing
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // not needed for these tests
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(java.net.ServerSocket socket) {
            return null; // not needed for these tests
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(
                ServerListener<RemoteReceiverClient> listener, java.util.concurrent.Executor executor) {
            return null; // not needed for these tests
        }
    }

    /**
     * A {@link SSLConfiguration} that returns a simple, fully initialised {@link SSLContext}
     * without touching the file system or keystores.  This guarantees that {@code start()}
     * will succeed in the test environment.
     */
    private static class TestSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object component) throws Exception {
            SSLContext ctx = SSLContext.getInstance("TLS");
            // Initialise with the default (null) key and trust managers – this works for a plain context.
            ctx.init(null, null, null);
            return ctx;
        }

        // The default implementation of {@code getParameters()} is sufficient;
        // we simply expose it to avoid any null‑pointer problems.
        @Override
        public SSLParametersConfiguration getParameters() {
            SSLParametersConfiguration params = super.getParameters();
            if (params == null) {
                params = new SSLParametersConfiguration();
                setParameters(params);
            }
            return params;
        }
    }

    @Test
    public void testGetSslCreatesDefaultWhenNoneSet() {
        TestAppender appender = new TestAppender();
        SSLConfiguration sslConfig = appender.getSsl();
        assertNotNull("Default SSLConfiguration should be created", sslConfig);
        // Subsequent calls must return the same instance (no new objects)
        assertSame("Subsequent getSsl() calls should return the same instance",
                sslConfig, appender.getSsl());
    }

    @Test
    public void testSetAndGetSsl() {
        TestAppender appender = new TestAppender();
        SSLConfiguration customConfig = new SSLConfiguration();
        appender.setSsl(customConfig);
        assertSame("The SSLConfiguration set via setSsl must be returned by getSsl",
                customConfig, appender.getSsl());
    }

    @Test
    public void testStartInitialisesSocketFactoryAndMarksStarted() {
        TestAppender appender = new TestAppender();

        // Provide a deterministic SSLConfiguration that will not throw.
        TestSSLConfiguration testConfig = new TestSSLConfiguration();
        appender.setSsl(testConfig);

        // Preconditions
        assertFalse("Appender should not be started before start()", appender.isStarted());
        assertNull("SocketFactory should be null before start()", appender.exposedServerSocketFactory());

        // Execute the method under test
        appender.start();

        // Verify life‑cycle flag
        assertTrue("Appender must be marked as started after start()", appender.isStarted());

        // Verify that a ConfigurableSSLServerSocketFactory has been created
        ServerSocketFactory factory = appender.exposedServerSocketFactory();
        assertNotNull("SocketFactory must be non‑null after start()", factory);
        assertTrue("SocketFactory must be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);

        // The underlying delegate should be the server socket factory from the SSLContext we created.
        ConfigurableSSLServerSocketFactory cfgFactory = (ConfigurableSSLServerSocketFactory) factory;
        // The delegate field is private; we verify indirectly by checking that calling
        // createServerSocket does not throw (it will use the delegate internally).
        try {
            cfgFactory.createServerSocket(0);
        } catch (Exception e) {
            fail("ConfigurableSSLServerSocketFactory should be usable after start(): " + e);
        }
    }

    @Test
    public void testGetServerSocketFactoryReturnsSameInstanceAfterStart() {
        TestAppender appender = new TestAppender();
        appender.setSsl(new TestSSLConfiguration());

        // First call before start should be null (protected field not yet initialised)
        assertNull("Before start, getServerSocketFactory should return null", appender.exposedServerSocketFactory());

        appender.start();

        ServerSocketFactory first = appender.exposedServerSocketFactory();
        assertNotNull("After start, factory must be non‑null", first);

        // Subsequent calls must return the same instance
        ServerSocketFactory second = appender.exposedServerSocketFactory();
        assertSame("Repeated calls must return the same ServerSocketFactory instance", first, second);
    }
}
