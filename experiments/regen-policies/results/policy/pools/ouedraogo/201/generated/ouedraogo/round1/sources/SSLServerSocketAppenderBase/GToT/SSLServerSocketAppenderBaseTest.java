package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.PreSerializationTransformer;


import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SSLServerSocketAppenderBase}.
 *
 * The tests cover:
 * 1. Public API contract (getSsl / setSsl / start).
 * 2. Normal execution paths.
 * 3. Edge‑cases such as a {@code null} SSL configuration and exceptions
 *    thrown while creating the {@link SSLContext}.
 *
 * A tiny concrete subclass {@code TestAppender} is used to satisfy the
 * abstract members of {@link SSLServerSocketAppenderBase}.  The subclass
 * also overrides {@code addError(..)} so that error information can be
 * inspected without needing a full Logback {@code Context}.
 */
public class SSLServerSocketAppenderBaseTest {

    /* -------------------------------------------------------------
     *  Helper concrete implementation of the abstract base class.
     * ------------------------------------------------------------- */
    private static class TestAppender extends SSLServerSocketAppenderBase<String> {
        private boolean superStartInvoked = false;
        private String errorMessage;
        private Throwable errorThrowable;

        // -----------------------------------------------------------------
        // Abstract members required by AbstractServerSocketAppender – they are
        // not needed for the tests and therefore are implemented as no‑ops.
        // -----------------------------------------------------------------
        @Override
        protected void postProcessEvent(String event) {
            // no‑op
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // not used in the tests
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(java.net.ServerSocket socket) {
            return null; // not used in the tests
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                         Executor executor) {
            return null; // not used in the tests
        }

        // -----------------------------------------------------------------
        // Capture the call to the superclass start() method.
        // -----------------------------------------------------------------
        @Override
        public void start() {
            super.start();
            superStartInvoked = true;
        }

        public boolean isSuperStartInvoked() {
            return superStartInvoked;
        }

        // -----------------------------------------------------------------
        // Capture error information instead of delegating to the real
        // ContextAwareBase implementation.
        // -----------------------------------------------------------------
        @Override
        protected void addError(String msg, Throwable ex) {
            this.errorMessage = msg;
            this.errorThrowable = ex;
        }

        public String getCapturedErrorMessage() {
            return errorMessage;
        }

        public Throwable getCapturedErrorThrowable() {
            return errorThrowable;
        }
    }

    /* -------------------------------------------------------------
     *  Simple SSLConfiguration that returns a real SSLContext.
     * ------------------------------------------------------------- */
    private static class GoodSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(SSLComponent component) throws Exception {
            SSLContext ctx = SSLContext.getInstance("TLS");
            ctx.init(null, null, null);
            return ctx;
        }

        @Override
        public SSLParametersConfiguration getParameters() {
            return new SSLParametersConfiguration();
        }
    }

    /* -------------------------------------------------------------
     *  SSLConfiguration that deliberately throws an exception while
     *  creating the SSLContext – used to test the error‑handling path.
     * ------------------------------------------------------------- */
    private static class BadSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(SSLComponent component) throws Exception {
            throw new Exception("forced failure");
        }

        @Override
        public SSLParametersConfiguration getParameters() {
            return new SSLParametersConfiguration();
        }
    }

    /* -------------------------------------------------------------
     *  SSLConfiguration that returns {@code null} for parameters.
     *  This triggers a NullPointerException inside {@code start()}.
     * ------------------------------------------------------------- */
    private static class NullParametersSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(SSLComponent component) throws Exception {
            SSLContext ctx = SSLContext.getInstance("TLS");
            ctx.init(null, null, null);
            return ctx;
        }

        @Override
        public SSLParametersConfiguration getParameters() {
            return null; // intentional
        }
    }

    /* =============================================================
     *  1. PUBLIC METHOD: getSsl()
     * ============================================================= */
    @Test
    public void getSsl_returnsDefaultWhenNoneSet() {
        TestAppender appender = new TestAppender();
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("Default SSLConfiguration must be created", cfg);
    }

    @Test
    public void setSsl_and_getSsl_returnSameInstance() {
        TestAppender appender = new TestAppender();
        SSLConfiguration custom = new GoodSSLConfiguration();
        appender.setSsl(custom);
        assertSame("getSsl should return the instance set via setSsl", custom, appender.getSsl());
    }

    @Test
    public void setSsl_null_then_getSsl_createsDefault() {
        TestAppender appender = new TestAppender();
        appender.setSsl(null);               // explicitly clear the configuration
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("After setting null, getSsl must create a default configuration", cfg);
    }

    /* =============================================================
     *  2. PUBLIC METHOD: start()
     * ============================================================= */
    @Test
    public void start_initialisesSocketFactory_and_callsSuperStart() throws Exception {
        TestAppender appender = new TestAppender();
        appender.setSsl(new GoodSSLConfiguration());

        // The appender does not need a real network port for this test.
        appender.setPort(0);
        appender.start();

        // Verify that the protected start() of the superclass was reached.
        assertTrue("Superclass start() should have been invoked", appender.isSuperStartInvoked());

        // Verify that a ConfigurableSSLServerSocketFactory has been created.
        ServerSocketFactory factory = appender.getServerSocketFactory();
        assertNotNull("SocketFactory must be non‑null after successful start()", factory);
        assertTrue("Factory must be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);
    }

    @Test
    public void start_capturesException_whenCreateContextFails() throws Exception {
        TestAppender appender = new TestAppender();
        appender.setSsl(new BadSSLConfiguration());

        appender.setPort(0);
        appender.start();

        // In the failure case the superclass start() is still called,
        // but the socket factory will stay null.
        assertNull("SocketFactory must remain null after a context creation failure",
                appender.getServerSocketFactory());

        // The overridden addError should have recorded the problem.
        assertNotNull("Error message must be captured", appender.getCapturedErrorMessage());
        assertNotNull("Error throwable must be captured", appender.getCapturedErrorThrowable());
        assertEquals("forced failure", appender.getCapturedErrorThrowable().getMessage());
    }

    @Test
    public void start_handlesNullParametersGracefully() throws Exception {
        TestAppender appender = new TestAppender();
        appender.setSsl(new NullParametersSSLConfiguration());

        appender.setPort(0);
        appender.start();

        // The NPE thrown inside start() is caught and reported via addError().
        assertNull("SocketFactory must be null when parameters are null", appender.getServerSocketFactory());
        assertNotNull("Error must be captured when parameters are null", appender.getCapturedErrorMessage());
        assertTrue("Captured error must be a NullPointerException",
                appender.getCapturedErrorThrowable() instanceof NullPointerException);
    }

    /* =============================================================
     *  3. PUBLIC METHOD: setSsl(SSLConfiguration)
     *    (already exercised by the tests above – a dedicated test
     *     just confirms that the method does not throw.)
     * ============================================================= */
    @Test
    public void setSsl_acceptsValidConfiguration() {
        TestAppender appender = new TestAppender();
        SSLConfiguration cfg = new GoodSSLConfiguration();
        // No exception should be thrown
        appender.setSsl(cfg);
        assertSame(cfg, appender.getSsl());
    }
}
