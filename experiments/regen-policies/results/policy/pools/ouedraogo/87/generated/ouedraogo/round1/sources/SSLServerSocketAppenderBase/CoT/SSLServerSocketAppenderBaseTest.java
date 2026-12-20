package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.After;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBaseTest {

    /** -------------------------------------------------------------
     *  Helper concrete implementation of the abstract class so that we
     *  can instantiate it and exercise the protected members.
     *  -----------------------------------------------------------------
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<String> {

        // Minimal stub implementations – they are never used by the
        // tests that focus on SSL handling.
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
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                        Executor executor) {
            return null;
        }
    }

    /** -------------------------------------------------------------
     *  A SSLConfiguration that always returns a working SSLContext.
     *  This avoids the need for real keystores in the unit tests.
     *  -----------------------------------------------------------------
     */
    private static class GoodSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object component) throws Exception {
            SSLContext ctx = SSLContext.getInstance("TLS");
            ctx.init(null, null, null);          // use the default (no key / trust managers)
            return ctx;
        }
    }

    /** -------------------------------------------------------------
     *  A SSLConfiguration that deliberately throws an exception when a
     *  context is requested – used to test the error‑handling path.
     *  -----------------------------------------------------------------
     */
    private static class BadSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object component) throws Exception {
            throw new IOException("forced failure while creating SSLContext");
        }
    }

    private TestAppender appender = new TestAppender();

    @After
    public void tearDown() {
        // Ensure the appender is stopped after each test to avoid stray threads.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /** -------------------------------------------------------------
     *  1. Public methods of SSLServerSocketAppenderBase
     *  --------------------------------------------------------------
     *  public void start()
     *  public SSLConfiguration getSsl()
     *  public void setSsl(SSLConfiguration ssl)
     *  --------------------------------------------------------------
     */

    /** -------------------------------------------------------------
     *  Test that getSsl() lazily creates a default SSLConfiguration
     *  when none has been set.
     *  --------------------------------------------------------------
     */
    @Test
    public void testGetSslCreatesDefaultWhenNull() {
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("Default SSLConfiguration should be created", cfg);
        // Subsequent calls should return the same instance
        assertSame("Subsequent getSsl() calls must return the same object",
                cfg, appender.getSsl());
    }

    /** -------------------------------------------------------------
     *  Test that setSsl(…) stores the supplied configuration and that
     *  getSsl() returns exactly that instance.
     *  --------------------------------------------------------------
     */
    @Test
    public void testSetSslStoresProvidedInstance() {
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame("getSsl() should return the instance supplied via setSsl",
                custom, appender.getSsl());
    }

    /** -------------------------------------------------------------
     *  Verify that start() creates a ConfigurableSSLServerSocketFactory
     *  and that the appender becomes started when the SSL context can be
     *  created successfully.
     *  --------------------------------------------------------------
     */
    @Test
    public void testStartInitialisesSocketFactory() {
        // Use a good configuration that can create a real SSLContext.
        appender.setSsl(new GoodSSLConfiguration());

        // Use an ephemeral port (0) so that the underlying AbstractServerSocketAppender
        // can bind without requiring privileged ports.
        appender.setPort(0);

        // Invoke start – it should not throw and should initialise the socket factory.
        appender.start();

        assertTrue("Appender should be marked as started", appender.isStarted());

        ServerSocketFactory factory = appender.getServerSocketFactory();
        assertNotNull("SocketFactory must be initialised", factory);
        assertTrue("Factory must be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);
    }

    /** -------------------------------------------------------------
     *  Edge‑case: SSLConfiguration.createContext throws an exception.
     *  The start() method must catch the exception and *not* propagate it.
     *  --------------------------------------------------------------
     */
    @Test
    public void testStartHandlesSslContextCreationFailureGracefully() {
        appender.setSsl(new BadSSLConfiguration());
        appender.setPort(0); // port value is irrelevant – start should fail before binding

        // The start method should swallow the exception and the appender must stay stopped.
        appender.start();

        assertFalse("Appender must not be started when SSL context creation fails",
                appender.isStarted());

        // The socket factory must remain null because initialisation never completed.
        assertNull("SocketFactory must stay null after failure", appender.getServerSocketFactory());
    }

    /** -------------------------------------------------------------
     *  Edge‑case: calling setSsl(null) and then getSsl() should still
     *  return a default non‑null configuration.
     *  --------------------------------------------------------------
     */
    @Test
    public void testSetSslNullResetsToDefault() {
        // First set a custom configuration.
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame(custom, appender.getSsl());

        // Now set null – the internal field becomes null.
        appender.setSsl(null);

        // getSsl() must lazily create a fresh default instance.
        SSLConfiguration afterReset = appender.getSsl();
        assertNotNull("After resetting to null, getSsl() must create a default configuration", afterReset);
        assertNotSame("The new instance must be different from the previous custom one", custom, afterReset);
    }

    /** -------------------------------------------------------------
     *  Verify that the socket factory created by start() really
     *  delegates to the underlying SSLServerSocketFactory (the one
     *  returned by the SSLContext).  We do this by creating a server
     *  socket and ensuring no IOException is thrown.
     *  --------------------------------------------------------------
     */
    @Test
    public void testCreatedSocketFactoryCanCreateServerSocket() throws Exception {
        appender.setSsl(new GoodSSLConfiguration());
        appender.setPort(0); // let the OS pick a free port
        appender.start();
        assertTrue(appender.isStarted());

        ServerSocketFactory factory = appender.getServerSocketFactory();
        // The factory should be able to create a server socket without error.
        ServerSocket socket = factory.createServerSocket(appender.getPort(), 0);
        assertNotNull("Factory should create a non‑null ServerSocket", socket);
        socket.close();
    }
}
