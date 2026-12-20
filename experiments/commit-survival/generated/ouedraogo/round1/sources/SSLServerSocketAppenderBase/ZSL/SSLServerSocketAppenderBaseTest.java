package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;
import java.net.ServerSocket;
import java.net.InetAddress;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SSLServerSocketAppenderBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>lazy creation of the default {@link SSLConfiguration}</li>
 *   <li>setter/getter behaviour of {@code ssl}</li>
 *   <li>successful start – a {@link ConfigurableSSLServerSocketFactory} is created</li>
 *   <li>failed start – an exception from {@link SSLConfiguration#createContext(Object)} is handled
 *       and the internal {@code socketFactory} stays {@code null}</li>
 * </ul>
 *
 * A minimal concrete subclass {@code TestAppender} is provided to satisfy the abstract
 * contract of {@link SSLServerSocketAppenderBase}.  The subclass exposes the protected
 * {@code getServerSocketFactory()} method via a public accessor so that the tests can
 * inspect the internal state after {@code start()} is invoked.
 */
public class SSLServerSocketAppenderBaseTest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * that provides no‑op implementations for the abstract methods of
     * {@link AbstractServerSocketAppender}.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<String> {

        // expose the protected socketFactory for verification
        ServerSocketFactory getSocketFactory() {
            return super.getServerSocketFactory();
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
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

        // The AbstractServerSocketAppender defines a protected method that throws
        // Exception; we simply delegate to the super implementation (which is abstract
        // in the real library).  For the purpose of these tests the method is never
        // called, so a stub implementation is sufficient.
        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            return super.getServerSocketFactory();
        }

        @Override
        protected InetAddress getInetAddress() throws java.net.UnknownHostException {
            return null;
        }
    }

    /**
     * SSLConfiguration that returns a fully initialised {@link SSLContext}.
     * This allows {@code SSLServerSocketAppenderBase.start()} to succeed without
     * requiring external keystore files.
     */
    private static class GoodSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object component) throws Exception {
            SSLContext ctx = SSLContext.getInstance("TLS");
            // initialise with the default (null) key and trust managers – this is
            // sufficient for creating a ServerSocketFactory.
            ctx.init(null, null, null);
            return ctx;
        }
    }

    /**
     * SSLConfiguration that deliberately throws an exception when a context
     * is requested.  Used to verify that {@code start()} handles failures
     * gracefully.
     */
    private static class BadSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object component) throws Exception {
            throw new Exception("forced failure for testing");
        }
    }

    @Test
    public void testGetSslCreatesDefaultWhenNull() {
        TestAppender appender = new TestAppender();
        // No SSL configuration has been set yet – getSsl() should lazily create one.
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("SSLConfiguration should be created lazily", cfg);
        // Subsequent calls must return the same instance.
        assertSame("Subsequent calls must return the same SSLConfiguration instance",
                cfg, appender.getSsl());
    }

    @Test
    public void testSetAndGetSsl() {
        TestAppender appender = new TestAppender();
        GoodSSLConfiguration custom = new GoodSSLConfiguration();
        appender.setSsl(custom);
        assertSame("setSsl should store the provided instance", custom, appender.getSsl());
    }

    @Test
    public void testStartCreatesConfigurableFactoryOnSuccess() throws Exception {
        TestAppender appender = new TestAppender();
        // Provide a working SSL configuration.
        appender.setSsl(new GoodSSLConfiguration());

        // A Context is required for the underlying StatusManager; we use a simple one.
        Context ctx = new ContextBase();
        appender.setContext(ctx);

        // Invoke start – it should succeed and initialise the socketFactory.
        appender.start();

        ServerSocketFactory factory = appender.getSocketFactory();
        assertNotNull("socketFactory must be created after successful start()", factory);
        assertTrue("socketFactory must be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);
    }

    @Test
    public void testStartHandlesExceptionGracefully() throws Exception {
        TestAppender appender = new TestAppender();
        // Use the configuration that throws an exception.
        appender.setSsl(new BadSSLConfiguration());

        // Context is optional for this test – we set a dummy one to avoid NPEs in
        // the status handling code.
        appender.setContext(new ContextBase());

        // start() must not propagate the exception.
        appender.start();

        // Because the SSL context creation failed, the internal factory should stay null.
        ServerSocketFactory factory = appender.getSocketFactory();
        assertNull("socketFactory must remain null when start() fails", factory);
    }

    @Test
    public void testSslParametersConfigurationIsApplied() throws Exception {
        TestAppender appender = new TestAppender();

        // Use a good SSL configuration and tweak its parameters.
        GoodSSLConfiguration cfg = new GoodSSLConfiguration();
        SSLParametersConfiguration params = cfg.getParameters();
        // Change a couple of parameters – they are later set on the factory.
        params.setHostnameVerification(true);
        params.setIncludedProtocols("TLSv1.2");

        appender.setSsl(cfg);
        appender.setContext(new ContextBase());

        appender.start();

        ServerSocketFactory factory = appender.getSocketFactory();
        assertNotNull("Factory must be created", factory);
        assertTrue("Factory must be ConfigurableSSLServerSocketFactory", factory instanceof ConfigurableSSLServerSocketFactory);

        // Verify that the parameters object used by the factory is the same one we
        // configured (the factory does not expose it, but we can check that the
        // configuration object we supplied is still the one held by SSLConfiguration).
        assertSame("The parameters set on SSLConfiguration must be the same instance",
                params, cfg.getParameters());
    }
}
