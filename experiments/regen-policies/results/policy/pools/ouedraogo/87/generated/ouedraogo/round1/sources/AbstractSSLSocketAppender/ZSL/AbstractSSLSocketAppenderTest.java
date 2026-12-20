package ch.qos.logback.core.net;
import ch.qos.logback.core.net.ssl.SSLComponent;


import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.Context;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.SocketFactory;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link AbstractSSLSocketAppender}.
 *
 * The class under test is abstract, therefore a minimal concrete subclass
 * {@code TestSSLSocketAppender} is defined inside the test file. The subclass
 * implements the abstract methods with no‑op behaviour and exposes the
 * protected {@code getSocketFactory()} method for verification.
 */
public class AbstractSSLSocketAppenderTest {

    /**
     * Minimal concrete implementation needed for testing the abstract base.
     */
    private static class TestSSLSocketAppender extends AbstractSSLSocketAppender<String> {

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for testing
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // not required for the current test suite
            return null;
        }

        /**
         * Exposes the protected {@code getSocketFactory()} method so that the
         * test can assert the concrete type created by {@code start()}.
         */
        public SocketFactory exposeSocketFactory() {
            return super.getSocketFactory();
        }
    }

    private TestSSLSocketAppender appender;
    private Context mockContext;

    @Before
    public void setUp() {
        appender = new TestSSLSocketAppender();
        mockContext = Mockito.mock(Context.class);
        // The appender inherits ContextAwareBase which provides setContext(...)
        appender.setContext(mockContext);
        // The socket appender requires a remote host; use a harmless dummy value.
        appender.setRemoteHost("localhost");
        appender.setPort(0); // any port is acceptable for the unit test
    }

    /**
     * Verifies that {@code getSsl()} lazily creates a default {@link SSLConfiguration}
     * when none has been supplied, and that the same instance is returned on
     * successive calls.
     */
    @Test
    public void testGetSslCreatesDefaultAndCachesIt() {
        // Initially no SSL configuration has been set.
        SSLConfiguration firstCall = appender.getSsl();
        assertNotNull("Default SSLConfiguration should be created", firstCall);

        // Subsequent calls must return the same instance (caching behaviour).
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent calls should return the cached SSLConfiguration", firstCall, secondCall);
    }

    /**
     * Ensures that a user‑supplied {@link SSLConfiguration} replaces the default
     * configuration.
     */
    @Test
    public void testSetSslOverridesDefault() {
        SSLConfiguration customConfig = new SSLConfiguration();
        appender.setSsl(customConfig);

        SSLConfiguration retrieved = appender.getSsl();
        assertSame("The SSLConfiguration set via setSsl() must be returned by getSsl()", customConfig, retrieved);
    }

    /**
     * Confirms that {@code start()} creates a {@link ConfigurableSSLSocketFactory},
     * sets the SSL parameters' context to the appender's context, and marks the
     * appender as started.
     *
     * The test uses a mocked {@link Context} to avoid pulling in the full Logback
     * runtime. The default {@link SSLConfiguration} is sufficient to produce a
     * functional {@link SSLContext} in the JVM.
     */
    @Test
    public void testStartInitialisesSocketFactoryAndParametersContext() {
        // Pre‑condition: socket factory is null before start().
        assertNull("SocketFactory should be null before start()", appender.exposeSocketFactory());

        // Act
        appender.start();

        // The appender must be marked as started.
        assertTrue("Appender should be started after successful start()", appender.isStarted());

        // Verify that a ConfigurableSSLSocketFactory has been created.
        SocketFactory sf = appender.exposeSocketFactory();
        assertNotNull("SocketFactory must not be null after start()", sf);
        assertThat(sf, instanceOf(ConfigurableSSLSocketFactory.class));

        // The SSLParametersConfiguration used by the appender should have its
        // context set to the one we injected earlier.
        SSLParametersConfiguration params = appender.getSsl().getParameters();
        assertThat("SSLParametersConfiguration should have the appender's context",
                params.getContext(), is((Context) mockContext));
    }

    /**
     * Validates that calling {@code start()} when the SSL configuration throws
     * an exception does not propagate the exception but records an error.
     *
     * Because we are not allowed to mock or subclass library internals, we
     * simulate a failure by providing an {@link SSLConfiguration} whose
     * {@code createContext} method is deliberately made to throw a checked
     * exception via a custom subclass defined in the test method.
     */
    @Test
    public void testStartHandlesSslConfigurationExceptionGracefully() {
        // Create a subclass of SSLConfiguration that forces an exception.
        class FailingSSLConfiguration extends SSLConfiguration {
            @Override
            public SSLContext createContext(SSLComponent component) throws Exception {
                throw new RuntimeException("forced failure");
            }
        }

        SSLConfiguration failingConfig = new FailingSSLConfiguration();
        appender.setSsl(failingConfig);

        // Replace the Context with a real simple implementation so that the
        // error can be recorded (StatusManager is not needed for the assertion).
        appender.setContext(mockContext);

        // Start the appender – the exception should be caught internally.
        appender.start();

        // The appender must not be marked as started because start() failed.
        assertFalse("Appender should not be started when SSL configuration fails", appender.isStarted());

        // Verify that an error was recorded via the ContextAwareBase mechanism.
        // Since we used a Mockito mock for Context, we can verify that
        // addError(String,Throwable) was invoked.
        Mockito.verify(mockContext, Mockito.atLeastOnce())
                .addError(Mockito.contains("forced failure"), Mockito.any(RuntimeException.class));
    }
}
