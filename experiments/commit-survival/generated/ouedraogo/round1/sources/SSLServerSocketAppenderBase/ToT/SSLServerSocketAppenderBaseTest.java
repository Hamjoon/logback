package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.PreSerializationTransformer;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import java.security.SSLContext;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBaseTest {

    /* --------------------------------------------------------------
     * Helper concrete implementation of the abstract base class.
     * Only the abstract methods are stubbed – they are not exercised
     * by the tests for SSLServerSocketAppenderBase.
     * -------------------------------------------------------------- */
    private static class TestAppender extends SSLServerSocketAppenderBase<String> {

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for testing
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(java.net.ServerSocket socket) {
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(
                ServerListener<RemoteReceiverClient> listener,
                java.util.concurrent.Executor executor) {
            return null;
        }

        /** expose the protected getServerSocketFactory() for the tests */
        public ServerSocketFactory exposeServerSocketFactory() {
            return super.getServerSocketFactory();
        }
    }

    /* --------------------------------------------------------------
     * A deterministic SSLConfiguration that returns a plain TLS
     * SSLContext (no keystore, no truststore).  This guarantees that
     * start() will succeed without touching the file‑system.
     * -------------------------------------------------------------- */
    private static class DeterministicSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(SSLComponent component) throws Exception {
            SSLContext ctx = SSLContext.getInstance("TLS");
            ctx.init(null, null, null);          // use default (insecure but sufficient for the test)
            return ctx;
        }
    }

    /* --------------------------------------------------------------
     * An SSLConfiguration whose createContext() deliberately throws
     * an exception – used to verify the error‑handling path in start().
     * -------------------------------------------------------------- */
    private static class FailingSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(SSLComponent component) throws Exception {
            throw new RuntimeException("forced failure");
        }
    }

    /* --------------------------------------------------------------
     * Test that getSsl() lazily creates a default configuration and
     * returns the same instance on subsequent calls.
     * -------------------------------------------------------------- */
    @Test
    public void getSsl_ShouldCreateDefaultWhenNull_AndReturnSameInstance() {
        TestAppender appender = new TestAppender();

        // first call creates the default instance
        SSLConfiguration first = appender.getSsl();
        assertNotNull("Default SSLConfiguration must not be null", first);

        // second call must return the very same object
        SSLConfiguration second = appender.getSsl();
        assertSame("Subsequent calls must return the same SSLConfiguration instance", first, second);
    }

    /* --------------------------------------------------------------
     * Test that setSsl() correctly replaces the internal configuration.
     * -------------------------------------------------------------- */
    @Test
    public void setSsl_ShouldReplaceConfiguration() {
        TestAppender appender = new TestAppender();
        DeterministicSSLConfiguration custom = new DeterministicSSLConfiguration();

        appender.setSsl(custom);
        assertSame("The SSLConfiguration set via setSsl must be returned by getSsl",
                custom, appender.getSsl());
    }

    /* --------------------------------------------------------------
     * Test the happy‑path of start():
     *   – a deterministic SSLContext is created,
     *   – SSLParametersConfiguration receives the appender’s Context,
     *   – a ConfigurableSSLServerSocketFactory is installed,
     *   – the appender becomes started.
     * -------------------------------------------------------------- */
    @Test
    public void start_ShouldInitializeSocketFactoryAndContext() {
        TestAppender appender = new TestAppender();

        // provide a concrete Context (ContextBase is the standard implementation)
        Context context = new ContextBase();
        appender.setContext(context);

        // plug in the deterministic SSLConfiguration
        DeterministicSSLConfiguration sslConf = new DeterministicSSLConfiguration();
        appender.setSsl(sslConf);

        // before start the factory must be null
        assertNull("SocketFactory must be null before start()", appender.exposeServerSocketFactory());

        // invoke start()
        appender.start();

        // after start we must have a ConfigurableSSLServerSocketFactory
        ServerSocketFactory factory = appender.exposeServerSocketFactory();
        assertNotNull("SocketFactory must be non‑null after start()", factory);
        assertTrue("Factory must be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);

        // verify that the SSLParametersConfiguration has been given the appender’s Context
        SSLParametersConfiguration params = sslConf.getParameters();
        assertSame("SSLParametersConfiguration must have the same Context as the appender",
                context, params.getContext());

        // the appender should report being started
        assertTrue("Appender should be started after successful start()", appender.isStarted());
    }

    /* --------------------------------------------------------------
     * Test that start() gracefully handles an exception coming from
     * SSLConfiguration.createContext(): the error is recorded, the
     * socket factory stays null and the appender is not marked as
     * started.
     * -------------------------------------------------------------- */
    @Test
    public void start_WhenSslContextCreationFails_ShouldLeaveAppenderUnstarted() {
        TestAppender appender = new TestAppender();
        appender.setContext(new ContextBase());
        appender.setSsl(new FailingSSLConfiguration());

        // invoke start(); exception must be caught internally
        appender.start();

        // socket factory must remain null because creation failed
        assertNull("SocketFactory must stay null when SSLContext creation fails",
                appender.exposeServerSocketFactory());

        // appender must not be marked as started
        assertFalse("Appender must not be started after a failure in start()", appender.isStarted());

        // an error status should have been added – we check the presence of at least one error
        // (ContextBase stores statuses; we inspect the StatusManager)
        assertTrue("At least one error status should be recorded",
                appender.getStatusManager().getCopyOfStatusList().stream()
                        .anyMatch(s -> s.getLevel() == ch.qos.logback.core.status.Status.ERROR));
    }
}
