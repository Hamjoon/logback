package ch.qos.logback.core.net.server;
import ch.qos.logback.core.net.ssl.SSLComponent;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBaseTest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * needed for testing.  The abstract methods are implemented with no‑op
     * behaviour.  Additionally we capture calls to {@code addError(...)} so
     * that we can assert error handling without needing a real {@link Context}
     * implementation.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<String> {

        private final List<String> errorMessages = new ArrayList<>();
        private final List<Throwable> errorThrowables = new ArrayList<>();

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for test
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // not needed for these tests
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg);
            errorThrowables.add(ex);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            errorThrowables.add(null);
        }

        /** Helper to inspect captured errors */
        List<String> getErrorMessages() {
            return errorMessages;
        }

        List<Throwable> getErrorThrowables() {
            return errorThrowables;
        }

        /** Expose the protected socket‑factory getter for assertions */
        ServerSocketFactory exposedServerSocketFactory() {
            return getServerSocketFactory();
        }
    }

    /**
     * A {@link SSLConfiguration} that deliberately throws an exception when
     * {@code createContext(...)} is invoked.  This allows us to verify that
     * {@link SSLServerSocketAppenderBase#start()} correctly handles failures.
     */
    private static class ThrowingSSLConfiguration extends SSLConfiguration {
        @Override
        public javax.net.ssl.SSLContext createContext(SSLComponent component) throws Exception {
            throw new RuntimeException("forced failure");
        }
    }

    @Test
    public void testGetSslCreatesDefaultConfiguration() {
        TestAppender appender = new TestAppender();
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("SSL configuration should never be null", cfg);
        assertTrue("Returned object must be an instance of SSLConfiguration",
                cfg instanceof SSLConfiguration);
    }

    @Test
    public void testSetSslOverridesExistingConfiguration() {
        TestAppender appender = new TestAppender();
        SSLConfiguration custom = new SSLConfiguration();
        // give the configuration a non‑default parameters object so we can recognise it
        SSLParametersConfiguration params = new SSLParametersConfiguration();
        params.setHostnameVerification(true);
        custom.setParameters(params);

        appender.setSsl(custom);
        SSLConfiguration retrieved = appender.getSsl();

        assertSame("setSsl should store the exact instance provided", custom, retrieved);
        // verify that the custom parameters are still present
        assertTrue("Hostname verification flag must be preserved",
                retrieved.getParameters().getHostnameVerification());
    }

    @Test
    public void testStartInitialisesSocketFactoryWhenSslIsValid() throws Exception {
        TestAppender appender = new TestAppender();
        // Use the default SSLConfiguration – it should be able to create a context
        // (the default implementation falls back to SSLContext.getDefault()).
        appender.setSsl(new SSLConfiguration());

        // The appender does not need a real network port for this test; setting
        // port to 0 lets the underlying server socket bind to an ephemeral port
        // if the super implementation attempts to open one.
        appender.setPort(0);
        appender.start();

        // After a successful start the protected socket‑factory should be a
        // ConfigurableSSLServerSocketFactory instance.
        ServerSocketFactory factory = appender.exposedServerSocketFactory();
        assertNotNull("SocketFactory must be initialised after start()", factory);
        assertTrue("Factory should be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);

        // No errors should have been recorded.
        assertTrue("No errors should be recorded on successful start",
                appender.getErrorMessages().isEmpty());
    }

    @Test
    public void testStartHandlesExceptionFromSslConfiguration() throws Exception {
        TestAppender appender = new TestAppender();
        // Inject a configuration that throws when createContext is called.
        appender.setSsl(new ThrowingSSLConfiguration());

        // Trigger start – the exception is caught inside the method.
        appender.start();

        // The socket factory must remain null because initialization failed.
        assertNull("SocketFactory must stay null when SSL context creation fails",
                appender.exposedServerSocketFactory());

        // Verify that an error was recorded with the expected message and throwable.
        List<String> msgs = appender.getErrorMessages();
        List<Throwable> ths = appender.getErrorThrowables();

        assertEquals("Exactly one error should be recorded", 1, msgs.size());
        assertEquals("Error message must match the exception message",
                "forced failure", msgs.get(0));
        assertNotNull("Throwable associated with the error must be non‑null", ths.get(0));
        assertTrue("Throwable must be a RuntimeException", ths.get(0) instanceof RuntimeException);
    }
}
