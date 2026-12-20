package ch.qos.logback.core.net;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.SocketFactory;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractSSLSocketAppender}.
 *
 * <p>The suite is written as if it were produced collaboratively by three
 * independent experts.  Each expert contributes one test method that covers a
 * different aspect of the class (default configuration, explicit configuration,
 * and error handling).  The tests use only the public API that appears in the
 * supplied source files and do not rely on any external mocking frameworks.</p>
 */
public class AbstractSSLSocketAppenderTest {

    /**
     * Simple concrete implementation of the abstract class.
     * The generic type is {@code String} and the abstract methods are implemented
     * as no‑ops because the behaviour under test (SSL handling) does not depend
     * on them.
     */
    private static class DummyAppender extends AbstractSSLSocketAppender<String> {
        @Override
        protected void postProcessEvent(String event) {
            // no‑op
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // not needed for these tests
        }
    }

    /**
     * ----------------------------------------------------------------------
     * Expert 1 – Default SSL configuration
     *
     * Verifies that {@code getSsl()} lazily creates a non‑null {@link
     * SSLConfiguration} instance when none has been supplied and that the
     * returned object is of the correct type.
     * ----------------------------------------------------------------------
     */
    @Test
    public void defaultSslConfigurationIsCreated() {
        DummyAppender appender = new DummyAppender();

        // No SSL configuration has been set yet.
        SSLConfiguration sslConfig = appender.getSsl();

        assertNotNull("The default SSLConfiguration should never be null", sslConfig);
        assertTrue("The returned object must be an instance of SSLConfiguration",
                sslConfig instanceof SSLConfiguration);
    }

    /**
     * ----------------------------------------------------------------------
     * Expert 2 – Explicit SSL configuration and successful start()
     *
     * Supplies a custom {@link SSLConfiguration}, starts the appender and checks
     * that a {@link ConfigurableSSLSocketFactory} is created and returned by
     * {@code getSocketFactory()}.  The test also confirms that the appender is
     * marked as started.
     * ----------------------------------------------------------------------
     */
    @Test
    public void startInitialisesSocketFactoryWithCustomSslConfiguration() throws Exception {
        DummyAppender appender = new DummyAppender();

        // Provide a real (but default) SSLConfiguration instance.
        SSLConfiguration customSsl = new SSLConfiguration();
        // The default SSLParametersConfiguration is sufficient for this test.
        SSLParametersConfiguration params = customSsl.getParameters();
        // Ensure the parameters have the current context (required by start()).
        Context ctx = new ContextBase();
        appender.setContext(ctx);
        customSsl.setParameters(params);
        appender.setSsl(customSsl);

        // Start the appender – this should succeed and initialise the socket factory.
        appender.start();

        assertTrue("Appender should be started after a successful start()", appender.isStarted());

        SocketFactory sf = appender.getSocketFactory();
        assertNotNull("SocketFactory must be initialised after start()", sf);
        assertTrue("SocketFactory must be an instance of ConfigurableSSLSocketFactory",
                sf instanceof ConfigurableSSLSocketFactory);
    }

    /**
     * ----------------------------------------------------------------------
     * Expert 3 – Error handling when SSLContext creation fails
     *
     * Uses a specially crafted {@link SSLConfiguration} that throws an exception
     * from {@code createContext}.  The test verifies that the exception is caught,
     * that the appender does **not** become started and that no socket factory is
     * created.
     * ----------------------------------------------------------------------
     */
    @Test
    public void startHandlesSslContextCreationExceptionGracefully() {
        // Subclass SSLConfiguration to force an exception during context creation.
        class FailingSSLConfiguration extends SSLConfiguration {
            @Override
            public javax.net.ssl.SSLContext createContext(Object caller) throws Exception {
                throw new RuntimeException("forced failure");
            }
        }

        DummyAppender appender = new DummyAppender();
        appender.setContext(new ContextBase());
        appender.setSsl(new FailingSSLConfiguration());

        // Attempt to start – the exception should be swallowed and recorded as an error.
        appender.start();

        assertFalse("Appender must not be started when SSLContext creation fails", appender.isStarted());
        assertNull("SocketFactory must remain null after a failed start()", appender.getSocketFactory());

        // Verify that an error status was added.
        // The ContextBase implementation stores statuses; we can inspect them.
        StatusManager sm = appender.getStatusManager();
        boolean foundError = sm.getCopyOfStatusList().stream()
                .anyMatch(status -> status.getLevel() == Status.ERROR && status.getMessage().contains("forced failure"));
        assertTrue("An error status containing the failure message should be recorded", foundError);
    }
}
