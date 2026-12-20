package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import java.net.ServerSocket;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SSLServerSocketAppenderBase}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Public API visibility (getSsl, setSsl, start, getServerSocketFactory)</li>
 *   <li>Normal behaviour (default SSLConfiguration creation, overriding configuration,
 *       successful start that creates a {@link ConfigurableSSLServerSocketFactory})</li>
 *   <li>Edge cases and exception handling (setting {@code null} configuration,
 *       start() handling a configuration that throws an exception)</li>
 * </ul>
 */
public class SSLServerSocketAppenderBaseTest {

    /**
     * Minimal concrete implementation of the abstract {@link SSLServerSocketAppenderBase}
     * required for testing. All abstract methods are stubbed – they are not exercised
     * by the current test suite.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<String> {
        @Override
        protected void postProcessEvent(String event) {
            // no‑op
        }

        @Override
        protected ch.qos.logback.core.spi.PreSerializationTransformer<String> getPST() {
            return null;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(
                ServerListener<RemoteReceiverClient> listener, Executor executor) {
            return null;
        }
    }

    /**
     * SSLConfiguration that returns a fully initialised {@link SSLContext}
     * without performing any key‑store lookup. This is safe for unit‑test
     * environments.
     */
    private static class GoodSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object component) throws Exception {
            SSLContext ctx = SSLContext.getInstance("TLS");
            // Initialise with the default (null) key‑ and trust‑managers – this
            // yields a context that can create server sockets.
            ctx.init(null, null, null);
            return ctx;
        }

        @Override
        public SSLParametersConfiguration getParameters() {
            // Use the default parameters configuration – it does not need any
            // special setup for the tests.
            return new SSLParametersConfiguration();
        }
    }

    /**
     * SSLConfiguration that deliberately throws an exception from
     * {@code createContext}. Used to verify that {@link SSLServerSocketAppenderBase#start()}
     * swallows the exception and does not re‑throw it.
     */
    private static class BadSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object component) throws Exception {
            throw new RuntimeException("simulated SSL context creation failure");
        }
    }

    /* --------------------------------------------------------------------- */
    /*  1.  Public API extraction – sanity checks (getSsl / setSsl)           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSslCreatesDefaultConfiguration() {
        TestAppender appender = new TestAppender();
        SSLConfiguration cfg1 = appender.getSsl();
        assertNotNull("Default SSLConfiguration should not be null", cfg1);
        SSLConfiguration cfg2 = appender.getSsl();
        assertSame("Subsequent calls must return the same instance", cfg1, cfg2);
    }

    @Test
    public void testSetSslOverridesDefault() {
        TestAppender appender = new TestAppender();
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame("Getter must return the instance supplied via setSsl()", custom, appender.getSsl());
    }

    @Test
    public void testSetSslNullCreatesNewDefaultOnNextGet() {
        TestAppender appender = new TestAppender();
        // First obtain the default instance
        SSLConfiguration default1 = appender.getSsl();
        // Explicitly set null
        appender.setSsl(null);
        SSLConfiguration default2 = appender.getSsl();
        assertNotNull("Getter must create a non‑null default after setSsl(null)", default2);
        // The newly created instance must be different from the one that existed before
        assertNotSame("A new default instance should be created after null assignment", default1, default2);
    }

    /* --------------------------------------------------------------------- */
    /*  2.  start() – normal behaviour (valid SSLConfiguration)              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartCreatesConfigurableFactoryWhenSslIsValid() {
        TestAppender appender = new TestAppender();
        appender.setSsl(new GoodSSLConfiguration());

        // The start() method should complete without throwing
        appender.start();

        // After a successful start the socket factory must be a ConfigurableSSLServerSocketFactory
        assertNotNull("socketFactory must be initialised after successful start()", appender.getServerSocketFactory());
        assertTrue("socketFactory should be an instance of ConfigurableSSLServerSocketFactory",
                appender.getServerSocketFactory() instanceof ConfigurableSSLServerSocketFactory);
    }

    /* --------------------------------------------------------------------- */
    /*  3.  start() – edge case (SSLConfiguration throws)                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartHandlesExceptionFromSslConfigurationGracefully() {
        TestAppender appender = new TestAppender();
        appender.setSsl(new BadSSLConfiguration());

        // start() must NOT propagate the RuntimeException from BadSSLConfiguration
        try {
            appender.start();
        } catch (Exception e) {
            fail("start() should swallow exceptions thrown by SSLConfiguration.createContext(): " + e);
        }

        // Because the creation failed, socketFactory should remain null
        assertNull("socketFactory must stay null when SSL context creation fails", appender.getServerSocketFactory());
    }

    /* --------------------------------------------------------------------- */
    /*  4.  getServerSocketFactory – verification after start                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetServerSocketFactoryReturnsFactorySetByStart() {
        TestAppender appender = new TestAppender();
        appender.setSsl(new GoodSSLConfiguration());

        // Before start the factory is null
        assertNull("Before start, socketFactory should be null", appender.getServerSocketFactory());

        appender.start();

        // After start it must be the same object returned by the protected getter
        ConfigurableSSLServerSocketFactory factory = (ConfigurableSSLServerSocketFactory) appender.getServerSocketFactory();
        assertNotNull("After start, socketFactory must be non‑null", factory);
    }
}
