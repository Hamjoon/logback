package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.PreSerializationTransformer;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Before;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SSLServerSocketAppenderBase}.
 *
 * The suite covers:
 * <ul>
 *   <li>Public method signatures extraction.</li>
 *   <li>Normal behaviour of {@code getSsl()}, {@code setSsl(SSLConfiguration)} and {@code start()}.</li>
 *   <li>Edge cases such as setting {@code null} SSL configuration and handling of
 *       exceptions thrown while creating the {@link SSLContext}.</li>
 * </ul>
 */
public class SSLServerSocketAppenderBaseTest {

    /** Simple concrete subclass used only for testing the abstract base class. */
    private static class TestAppender extends SSLServerSocketAppenderBase<String> {

        private String lastErrorMessage;
        private Throwable lastErrorThrowable;

        /** expose the protected {@code getServerSocketFactory()} for assertions. */
        ServerSocketFactory exposedGetServerSocketFactory() {
            return super.getServerSocketFactory();
        }

        @Override
        protected void addError(String msg, Throwable ex) {
            this.lastErrorMessage = msg;
            this.lastErrorThrowable = ex;
        }

        @Override
        protected void addError(String msg) {
            this.lastErrorMessage = msg;
            this.lastErrorThrowable = null;
        }

        String getLastErrorMessage() {
            return lastErrorMessage;
        }

        Throwable getLastErrorThrowable() {
            return lastErrorThrowable;
        }

        /** Abstract methods required by {@link AbstractServerSocketAppender}. */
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

    private TestAppender appender;
    private Context context;

    @Before
    public void setUp() {
        appender = new TestAppender();
        context = new ContextBase(); // simple concrete Context implementation
        appender.setContext(context);
    }

    // ----------------------------------------------------------------------
    //  1.  Public method signatures (extracted for documentation)
    // ----------------------------------------------------------------------
    //
    // protected ServerSocketFactory getServerSocketFactory()
    // public void start()
    // public SSLConfiguration getSsl()
    // public void setSsl(SSLConfiguration ssl)

    // ----------------------------------------------------------------------
    //  2.  Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testGetSsl_ReturnsDefaultWhenNotSet() {
        // Initially no SSL configuration has been provided
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("Default SSLConfiguration should never be null", cfg);
        // Subsequent calls must return the *same* instance (cached)
        SSLConfiguration cfg2 = appender.getSsl();
        assertSame("Subsequent getSsl() calls should return the same object", cfg, cfg2);
    }

    @Test
    public void testSetAndGetSsl_UsesProvidedInstance() {
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame("getSsl() should return the instance that was set via setSsl()", custom, appender.getSsl());
    }

    @Test
    public void testSetSsl_NullCreatesDefaultOnNextGet() {
        // Explicitly set null – the contract says a default will be created lazily
        appender.setSsl(null);
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("After setting null, getSsl() must create a default instance", cfg);
    }

    @Test
    public void testStart_WithDefaultSslConfiguration_CreatesSocketFactory() {
        // Default configuration should be sufficient for a successful start
        appender.start();

        ServerSocketFactory factory = appender.exposedGetServerSocketFactory();
        assertNotNull("SocketFactory must be created after a successful start()", factory);
        assertTrue("The created factory must be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);

        // No error should have been recorded
        assertNull("No error should have been logged on successful start", appender.getLastErrorMessage());
        assertNull("No throwable should have been stored on successful start", appender.getLastErrorThrowable());
    }

    // ----------------------------------------------------------------------
    //  3.  Edge‑case / exception handling tests
    // ----------------------------------------------------------------------

    /**
     * A {@link SSLConfiguration} that deliberately throws an exception when
     * {@code createContext(Object)} is invoked. This forces the {@code start()}
     * method to hit its error‑handling path.
     */
    private static class FailingSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object component) throws Exception {
            throw new Exception("simulated SSL context creation failure");
        }
    }

    @Test
    public void testStart_WhenSslConfigurationThrows_RecordsError() {
        // Install a configuration that will fail
        appender.setSsl(new FailingSSLConfiguration());

        // Invoke start – it should catch the exception and call addError()
        appender.start();

        // The socket factory must remain null because creation failed
        assertNull("SocketFactory must stay null when SSL context creation fails",
                appender.exposedGetServerSocketFactory());

        // Verify that the error was captured via our overridden addError()
        assertNotNull("An error message must have been recorded", appender.getLastErrorMessage());
        assertTrue("Error message should contain the simulated failure text",
                appender.getLastErrorMessage().contains("simulated SSL context creation failure"));
        assertNotNull("The original throwable must be stored", appender.getLastErrorThrowable());
        assertEquals("Throwable message must match the simulated failure",
                "simulated SSL context creation failure", appender.getLastErrorThrowable().getMessage());
    }

    // ----------------------------------------------------------------------
    //  4.  Verification of protected getServerSocketFactory() visibility
    // ----------------------------------------------------------------------
    @Test
    public void testProtectedGetServerSocketFactory_IsOverriddenCorrectly() {
        // Before start, the factory should be null
        assertNull("Before start, the socket factory must be null", appender.exposedGetServerSocketFactory());

        // After a successful start, it must be non‑null
        appender.start();
        assertNotNull("After start, the socket factory must be non‑null", appender.exposedGetServerSocketFactory());
    }
}
