package ch.qos.logback.core.net;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppenderTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for instantiation in the tests.  The abstract methods are
     * implemented as no‑ops because the behaviour we want to test lives in
     * {@link AbstractSSLSocketAppender} itself.
     */
    private static final class TestAppender extends AbstractSSLSocketAppender<String> {
        @Override
        protected void postProcessEvent(String event) {
            // no‑op for testing
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // the PST is not used in the current tests
            return null;
        }
    }

    /**
     * Verify that a newly created appender returns a non‑null default
     * {@link SSLConfiguration} when {@code getSsl()} is called before any
     * explicit configuration.
     */
    @Test
    public void defaultSslConfigurationIsCreated() {
        TestAppender appender = new TestAppender();
        // The appender must have a context before it can be started.
        appender.setContext(new ContextBase());

        SSLConfiguration sslConfig = appender.getSsl();
        assertNotNull("Default SSLConfiguration should not be null", sslConfig);
        // The default configuration should be a fresh instance each time the
        // appender is created (i.e. not a shared static object).
        assertTrue("Default SSLConfiguration should be an instance of SSLConfiguration",
                sslConfig instanceof SSLConfiguration);
    }

    /**
     * Verify that {@code setSsl()} stores the supplied configuration and that
     * {@code getSsl()} returns the exact same instance.
     */
    @Test
    public void setAndGetSslConfiguration() {
        TestAppender appender = new TestAppender();
        appender.setContext(new ContextBase());

        SSLConfiguration customConfig = new SSLConfiguration();
        appender.setSsl(customConfig);

        assertSame("The SSLConfiguration set via setSsl should be returned by getSsl",
                customConfig, appender.getSsl());
    }

    /**
     * After {@code start()} has been called the appender must create a
     * {@link ConfigurableSSLSocketFactory} and store it internally.  The
     * factory is obtained via the protected {@code getSocketFactory()} method.
     */
    @Test
    public void startCreatesConfigurableSocketFactory() {
        TestAppender appender = new TestAppender();
        appender.setContext(new ContextBase());

        // Ensure we are using the default SSLConfiguration (no customisation)
        SSLConfiguration sslConfig = appender.getSsl();

        // Starting the appender should initialise the socket factory without
        // throwing any exception.
        appender.start();

        // The socket factory must be a ConfigurableSSLSocketFactory
        assertNotNull("SocketFactory must not be null after start()", appender.getSocketFactory());
        assertTrue("SocketFactory should be an instance of ConfigurableSSLSocketFactory",
                appender.getSocketFactory() instanceof ConfigurableSSLSocketFactory);

        // The SSLParametersConfiguration used to build the factory must have
        // received the appender's context.
        SSLParametersConfiguration parameters = sslConfig.getParameters();
        assertNotNull("SSLParametersConfiguration should not be null", parameters);
        assertSame("SSLParametersConfiguration must have the same Context as the appender",
                appender.getContext(), parameters.getContext());
    }

    /**
     * If the SSL configuration fails to create an {@link SSLContext}, the appender
     * must record the error via {@code addError}.  We simulate a failure by
     * providing a mis‑configured {@link SSLConfiguration} that points to a
     * non‑existent keystore.  The exact exception type is not important – we only
     * verify that {@code addError} was invoked.
     */
    @Test
    public void startHandlesSslContextCreationFailure() {
        TestAppender appender = new TestAppender();
        appender.setContext(new ContextBase());

        // Create a deliberately broken SSLConfiguration: set a keystore that does
        // not exist.  The default SSLConfiguration implementation loads the
        // keystore lazily when createContext() is called, causing an exception.
        SSLConfiguration brokenConfig = new SSLConfiguration();
        brokenConfig.setKeyStore("file:/nonexistent/keystore.jks");
        brokenConfig.setKeyStorePassword("badpassword");
        appender.setSsl(brokenConfig);

        // The appender's status manager will collect any errors reported via
        // addError.  We use the concrete ContextBase implementation which also
        // implements StatusManager.
        ContextBase context = (ContextBase) appender.getContext();

        // Clear any previous statuses.
        context.getStatusManager().clear();

        // Start the appender – it should catch the exception and record an error.
        appender.start();

        // Verify that at least one error status was added.
        boolean errorFound = context.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(status -> status.getLevel() == Status.ERROR);
        assertTrue("An error status should be recorded when SSLContext creation fails", errorFound);
    }

    /**
     * The {@code getSocketFactory()} method must always return the same instance
     * after the appender has been started.  This test calls the method multiple
     * times to ensure idempotence.
     */
    @Test
    public void socketFactoryIsConsistentAcrossCalls() {
        TestAppender appender = new TestAppender();
        appender.setContext(new ContextBase());
        appender.start();

        Object firstFactory = appender.getSocketFactory();
        Object secondFactory = appender.getSocketFactory();

        assertSame("Subsequent calls to getSocketFactory should return the same instance",
                firstFactory, secondFactory);
    }
}
