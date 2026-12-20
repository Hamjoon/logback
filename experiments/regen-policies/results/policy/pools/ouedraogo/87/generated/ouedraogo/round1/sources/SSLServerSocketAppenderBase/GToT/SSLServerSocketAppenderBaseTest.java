package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.PreSerializationTransformer;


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
 * The tests cover:
 * <ul>
 *   <li>Public API (getSsl / setSsl)</li>
 *   <li>Behaviour of {@code start()} – normal initialisation and error handling</li>
 *   <li>Edge cases such as {@code setSsl(null)}</li>
 * </ul>
 *
 * Because {@code SSLServerSocketAppenderBase} is abstract a tiny concrete
 * subclass is provided inside the test file.  All abstract methods are given
 * trivial implementations that are sufficient for the tests – they are not
 * exercised directly.
 */
public class SSLServerSocketAppenderBaseTest {

    /** Simple concrete implementation used for all tests. */
    private static class TestAppender extends SSLServerSocketAppenderBase<String> {

        /** expose the protected {@code getServerSocketFactory()} for assertions. */
        ServerSocketFactory exposeServerSocketFactory() {
            return super.getServerSocketFactory();
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for test purposes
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

    /** SSLConfiguration that deliberately throws when a context is requested. */
    private static class ThrowingSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object component) {
            throw new RuntimeException("forced failure");
        }
    }

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
        // give the appender a minimal context so that status handling works
        appender.setContext(new ContextBase());
    }

    /* --------------------------------------------------------------
     *  1.  Public getter / setter for the SSL configuration
     * -------------------------------------------------------------- */

    @Test
    public void getSsl_returnsDefaultWhenNoneSet() {
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("Default SSLConfiguration must not be null", cfg);
    }

    @Test
    public void setSsl_thenGetSsl_returnsSameInstance() {
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame("Getter must return the instance supplied via setter", custom, appender.getSsl());
    }

    @Test
    public void setSsl_null_thenGetSsl_returnsNewDefault() {
        appender.setSsl(null);
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("After setting null, getter must create a default configuration", cfg);
    }

    /* --------------------------------------------------------------
     *  2.  Normal start() – should initialise a ConfigurableSSLServerSocketFactory
     * -------------------------------------------------------------- */

    @Test
    public void start_initialisesSocketFactory() {
        appender.start(); // normal start
        ServerSocketFactory factory = appender.exposeServerSocketFactory();
        assertNotNull("SocketFactory must be initialised after start()", factory);
        assertTrue("Factory must be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);
    }

    /* --------------------------------------------------------------
     *  3.  Edge case – SSLConfiguration that throws while creating the context
     * -------------------------------------------------------------- */

    @Test
    public void start_whenSslConfigurationThrows_keepsFactoryNull() {
        // inject a configuration that will throw an exception
        appender.setSsl(new ThrowingSSLConfiguration());

        // start should swallow the exception and NOT set the socket factory
        appender.start();

        ServerSocketFactory factory = appender.exposeServerSocketFactory();
        assertNull("Factory must remain null when SSL context creation fails", factory);
    }

    /* --------------------------------------------------------------
     *  4.  Additional edge case – verify that start() does not throw
     * -------------------------------------------------------------- */

    @Test
    public void start_neverPropagatesException() {
        // use the throwing configuration again – the method must handle it internally
        appender.setSsl(new ThrowingSSLConfiguration());
        try {
            appender.start(); // should not throw
        } catch (Exception e) {
            fail("start() must swallow all exceptions, but it threw: " + e);
        }
    }
}
