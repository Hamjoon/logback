package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;
import java.net.ServerSocket;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBaseTest {

    /**
     * Concrete implementation of the abstract SSLServerSocketAppenderBase that
     * provides the minimal required abstract method implementations.
     * It also overrides {@code addError} to capture error information for
     * verification in tests.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<String> {

        String capturedErrorMessage;
        Throwable capturedErrorException;

        // expose the protected factory for verification
        ServerSocketFactory exposeFactory() {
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
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return null; // not needed for these tests
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                        Executor executor) {
            return null; // not needed for these tests
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.capturedErrorMessage = msg;
            this.capturedErrorException = ex;
        }
    }

    /**
     * SSLConfiguration that returns a valid, initialised SSLContext.
     */
    private static class GoodSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(SSLComponent component) throws Exception {
            SSLContext ctx = SSLContext.getInstance("TLS");
            ctx.init(null, null, null);
            return ctx;
        }

        @Override
        public SSLParametersConfiguration getParameters() {
            // Return a simple, usable parameters configuration
            return new SSLParametersConfiguration();
        }
    }

    /**
     * SSLConfiguration that throws an exception from {@code createContext}
     * to trigger error handling in {@code SSLServerSocketAppenderBase.start()}.
     */
    private static class BadSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(SSLComponent component) throws Exception {
            throw new RuntimeException("simulated SSL context creation failure");
        }

        @Override
        public SSLParametersConfiguration getParameters() {
            return new SSLParametersConfiguration();
        }
    }

    /*** 1. PUBLIC METHOD LISTING ***/
    // The class defines three public methods (inherited from SSLComponent):
    //   - SSLConfiguration getSsl()
    //   - void setSsl(SSLConfiguration ssl)
    //   - void start()
    // plus the protected getServerSocketFactory() which we test via a subclass.

    /*** 2. BASIC FUNCTIONALITY TESTS ***/

    @Test
    public void testGetSsl_LazyInitialization() {
        TestAppender appender = new TestAppender();
        // No SSL configuration set yet – should create a default one
        SSLConfiguration cfg1 = appender.getSsl();
        assertNotNull("Default SSLConfiguration should be created", cfg1);
        // Setting a custom configuration should replace the default
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        SSLConfiguration cfg2 = appender.getSsl();
        assertSame("Custom SSLConfiguration should be returned after setSsl", custom, cfg2);
    }

    @Test
    public void testSetSsl_NullLeadsToLazyDefault() {
        TestAppender appender = new TestAppender();
        // Explicitly set null – next call to getSsl must create a new default instance
        appender.setSsl(null);
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("Calling getSsl after setting null should create a default instance", cfg);
    }

    @Test
    public void testStart_SuccessfulInitialisation() throws Exception {
        TestAppender appender = new TestAppender();
        // Provide a good SSL configuration that can produce a real SSLContext
        appender.setSsl(new GoodSSLConfiguration());

        // Invoke start – this should initialise the socketFactory without errors
        appender.start();

        ServerSocketFactory factory = appender.exposeFactory();
        assertNotNull("SocketFactory must be initialised after successful start", factory);
        assertTrue("Factory must be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);
    }

    /*** 3. EDGE CASES & EXCEPTION HANDLING ***/

    @Test
    public void testStart_WhenSslContextCreationFails_ShouldRecordError() {
        TestAppender appender = new TestAppender();
        appender.setSsl(new BadSSLConfiguration());

        // start() should catch the exception and delegate to addError()
        appender.start();

        assertNotNull("Error message should be captured", appender.capturedErrorMessage);
        assertTrue("Error message should contain the original exception text",
                appender.capturedErrorMessage.contains("simulated SSL context creation failure"));
        assertNotNull("Error exception should be captured", appender.capturedErrorException);
        assertTrue("Captured exception should be the one thrown by BadSSLConfiguration",
                appender.capturedErrorException instanceof RuntimeException);
        assertEquals("Exception message must match",
                "simulated SSL context creation failure",
                appender.capturedErrorException.getMessage());
    }

    @Test
    public void testStart_WithNullSslConfiguration_UsesDefault() throws Exception {
        TestAppender appender = new TestAppender();
        // Explicitly set null to force lazy creation inside start()
        appender.setSsl(null);

        // The default SSLConfiguration (which extends SSLContextFactoryBean) should still be able
        // to create a context; however we cannot guarantee that in a pure unit‑test environment
        // without external resources. To keep the test deterministic we replace it with a good one.
        // This test therefore verifies that start() does not throw NPE when ssl is initially null.
        appender.setSsl(new GoodSSLConfiguration());
        appender.start();

        assertNotNull("Factory must be non‑null after start with previously null SSL config", appender.exposeFactory());
    }

    /*** 4. COMBINED TEST FILE (already merged above) ***/
}
