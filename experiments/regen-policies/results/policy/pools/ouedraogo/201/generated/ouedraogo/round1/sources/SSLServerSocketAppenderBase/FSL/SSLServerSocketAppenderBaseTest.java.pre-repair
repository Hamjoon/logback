package ch.qos.logback.core.net.server;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SSLServerSocketAppenderBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default SSL configuration creation (lazy init).</li>
 *   <li>Setting a custom SSL configuration.</li>
 *   <li>Successful {@code start()} execution – the socket factory must be a
 *       {@link ConfigurableSSLServerSocketFactory} and the SSL parameters must
 *       receive the appender's context.</li>
 *   <li>Error handling when the SSL configuration cannot create a context.</li>
 * </ul>
 */
public class SSLServerSocketAppenderBaseTest {

    /**
     * Minimal concrete implementation of the abstract base class.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<String> {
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
                ServerListener<RemoteReceiverClient> listener, Executor executor) {
            return null; // not needed for these tests
        }

        /** Expose the protected {@code getServerSocketFactory()} for assertions. */
        ServerSocketFactory exposeFactory() {
            return getServerSocketFactory();
        }
    }

    /**
     * SSLConfiguration that always returns a simple, initialized {@link SSLContext}.
     */
    private static class GoodSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(SSLComponent component) throws Exception {
            SSLContext ctx = SSLContext.getInstance("TLS");
            // Initialise with the default KeyManager/TrustManager (null = use defaults)
            ctx.init(null, null, null);
            return ctx;
        }
    }

    /**
     * SSLConfiguration that throws an exception while creating the SSLContext.
     */
    private static class BadSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(SSLComponent component) throws Exception {
            throw new RuntimeException("simulated SSL init failure");
        }
    }

    @Test
    public void getSsl_returnsDefaultWhenNotSet_andReturnsSameInstance() {
        TestAppender appender = new TestAppender();
        // No explicit SSL configuration – a default one must be created lazily.
        SSLConfiguration first = appender.getSsl();
        assertNotNull("Default SSLConfiguration should not be null", first);
        // Subsequent calls must return the *same* instance (no re‑creation).
        SSLConfiguration second = appender.getSsl();
        assertSame("Subsequent getSsl() calls should return the same instance", first, second);
    }

    @Test
    public void setSsl_overwritesExistingConfiguration() {
        TestAppender appender = new TestAppender();
        SSLConfiguration custom = new GoodSSLConfiguration();
        appender.setSsl(custom);
        assertSame("The SSL configuration set via setSsl() must be returned by getSsl()", custom, appender.getSsl());
    }

    @Test
    public void start_initialisesSocketFactory_andSetsParametersContext() throws Exception {
        TestAppender appender = new TestAppender();
        // Provide a good SSL configuration that can create a real SSLContext.
        GoodSSLConfiguration sslConf = new GoodSSLConfiguration();
        SSLParametersConfiguration params = sslConf.getParameters();
        // Ensure the parameters start with a null context.
        assertNull("Parameters should not have a context before start()", params.getContext());

        appender.setSsl(sslConf);
        // The appender needs a context (required by ContextAwareBase).
        appender.setContext(new ContextBase());

        // Invoke the method under test.
        appender.start();

        // After a successful start, the appender must be marked as started.
        assertTrue("Appender should be started after successful start()", appender.isStarted());

        // The socket factory created by the base class must be a ConfigurableSSLServerSocketFactory.
        ServerSocketFactory factory = appender.exposeFactory();
        assertNotNull("SocketFactory must not be null after start()", factory);
        assertTrue("SocketFactory must be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);

        // The SSLParametersConfiguration used by the SSLConfiguration must now hold the appender's context.
        assertSame("SSLParametersConfiguration.context must be the appender's context",
                appender.getContext(), params.getContext());
    }

    @Test
    public void start_handlesExceptionFromSslConfiguration_andDoesNotStart() throws Exception {
        TestAppender appender = new TestAppender();
        BadSSLConfiguration badSsl = new BadSSLConfiguration();
        appender.setSsl(badSsl);
        appender.setContext(new ContextBase());

        // The start() method must swallow the exception and record an error status.
        appender.start();

        // Because the SSL initialization failed, the appender must NOT be marked as started.
        assertFalse("Appender must not be started when SSL initialization fails", appender.isStarted());

        // The socket factory must remain null.
        assertNull("SocketFactory must be null after failed start()", appender.exposeFactory());

        // Verify that an error has been added to the status manager.
        // ContextBase stores statuses; we can inspect its list via reflection because the API does not expose it directly.
        // The implementation of ContextBase adds a Status object for each error; we check that at least one status
        // contains the expected message.
        boolean foundError = appender.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(status -> status.getMessage().contains("simulated SSL init failure"));
        assertTrue("An error status containing the exception message must be recorded", foundError);
    }
}
