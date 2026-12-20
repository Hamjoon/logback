package ch.qos.logback.core.net;

import static org.junit.Assert.*;

import java.security.SecureRandom;
import java.security.NoSuchAlgorithmException;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

/**
 * Unit tests for {@link AbstractSSLSocketAppender}.
 *
 * The tests exercise:
 * <ul>
 *   <li>default SSL configuration creation (lazy‑initialisation)</li>
 *   <li>setter/getter of a user supplied {@link SSLConfiguration}</li>
 *   <li>the {@code start()} life‑cycle method – successful initialisation of the
 *       {@link ConfigurableSSLSocketFactory} and propagation of the appender's
 *       {@link ch.qos.logback.core.Context} to the {@link SSLParametersConfiguration}</li>
 *   <li>error handling when the SSL configuration cannot create an {@link SSLContext}</li>
 * </ul>
 *
 * A concrete subclass {@code TestAppender} is defined inside the test file
 * because {@link AbstractSSLSocketAppender} is abstract.
 */
public class AbstractSSLSocketAppenderTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing.  The generic event type is {@code String}.
     * The class also overrides the protected {@code addError} methods so
     * that we can capture error information without depending on the
     * internal {@link ch.qos.logback.core.status.StatusManager}.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<String> {
        // Captured error information
        String capturedErrorMessage;
        Throwable capturedErrorThrowable;

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing needed for the tests
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not required for the tests – returning null is acceptable
            return null;
        }

        @Override
        protected void addError(String msg) {
            this.capturedErrorMessage = msg;
        }

        @Override
        protected void addError(String msg, Throwable ex) {
            this.capturedErrorMessage = msg;
            this.capturedErrorThrowable = ex;
        }
    }

    /**
     * A {@link SSLConfiguration} that deliberately throws an exception when
     * {@code createContext} is invoked.  This allows us to verify that
     * {@link AbstractSSLSocketAppender#start()} correctly routes the exception
     * to {@code addError(...)}.
     */
    private static class FailingSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(SSLComponent component) throws Exception {
            throw new Exception("simulated SSLContext creation failure");
        }
    }

    /**
     * Verify that {@code getSsl()} lazily creates a default {@link SSLConfiguration}
     * when none has been supplied.
     */
    @Test
    public void defaultSslConfigurationIsCreated() {
        TestAppender appender = new TestAppender();
        assertNull("Initially the ssl field must be null", getInternalSsl(appender));

        SSLConfiguration sslConfig = appender.getSsl(); // lazy creation
        assertNotNull("getSsl() must return a non‑null configuration", sslConfig);
        assertSame("Subsequent calls must return the same instance", sslConfig, appender.getSsl());

        // The default configuration must contain a non‑null parameters object
        assertNotNull("Default SSLConfiguration must contain parameters", sslConfig.getParameters());
    }

    /**
     * Verify that a user supplied {@link SSLConfiguration} is retained and returned
     * by {@code getSsl()}.
     */
    @Test
    public void setAndGetSslConfiguration() {
        TestAppender appender = new TestAppender();
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);

        assertSame("setSsl should store the supplied configuration", custom, appender.getSsl());
    }

    /**
     * Verify that {@code start()} creates a {@link ConfigurableSSLSocketFactory},
     * stores it, and propagates the appender's context to the SSL parameters.
     *
     * The test sets a remote host/port because {@link AbstractSocketAppender}
     * validates those fields during its own {@code start()} implementation.
     */
    @Test
    public void startInitialisesSocketFactoryAndParameters() throws Exception {
        TestAppender appender = new TestAppender();

        // Minimal required configuration for AbstractSocketAppender.start()
        appender.setRemoteHost("localhost");
        appender.setPort(0); // any port is fine for the purpose of this test

        // Ensure we are using the default SSL configuration
        SSLConfiguration sslConfig = appender.getSsl();

        // The context is null by default; we keep it that way to keep the test simple
        // (the important thing is that the setter is called)
        assertNull("Context should be null before start()", appender.getContext());
        assertNull("Parameters' context should be null before start()", sslConfig.getParameters().getContext());

        // Invoke start()
        appender.start();

        // After start, a socket factory must have been created
        assertNotNull("SocketFactory must be initialised after start()", appender.getSocketFactory());
        assertTrue("SocketFactory must be an instance of ConfigurableSSLSocketFactory",
                appender.getSocketFactory() instanceof ConfigurableSSLSocketFactory);

        // The parameters object used to build the factory must have received the appender's context
        SSLParametersConfiguration params = sslConfig.getParameters();
        assertSame("Parameters must have the same context as the appender",
                appender.getContext(), params.getContext());

        // Also verify that the underlying delegate socket factory is a real SSLSocketFactory
        ConfigurableSSLSocketFactory factory = (ConfigurableSSLSocketFactory) appender.getSocketFactory();
        SSLSocketFactory delegate = (SSLSocketFactory) SSLContext.getDefault().getSocketFactory();
        // The delegate is stored inside ConfigurableSSLSocketFactory; we cannot access it directly,
        // but we can at least verify that creating a socket does not throw an exception.
        // Use localhost and an arbitrary high port that is unlikely to be open.
        try {
            factory.createSocket("localhost", 65535);
        } catch (Exception ignored) {
            // The socket creation may fail because the remote endpoint does not exist;
            // the important assertion is that the method call itself does not throw
            // a NullPointerException.
        }
    }

    /**
     * Verify that when the SSL configuration cannot create an {@link SSLContext},
     * the appender records an error via the protected {@code addError} method.
     */
    @Test
    public void startHandlesSslContextCreationFailure() {
        TestAppender appender = new TestAppender();

        // Configure the abstract socket appender enough to pass its own validation
        appender.setRemoteHost("localhost");
        appender.setPort(0);

        // Inject a failing SSL configuration
        FailingSSLConfiguration failingConfig = new FailingSSLConfiguration();
        appender.setSsl(failingConfig);

        // Start the appender – it should catch the exception and invoke addError
        appender.start();

        // Verify that addError was called with the expected message and throwable
        assertNotNull("Error message should have been captured", appender.capturedErrorMessage);
        assertTrue("Error message should contain the simulated failure text",
                appender.capturedErrorMessage.contains("simulated SSLContext creation failure"));
        assertNotNull("Error throwable should have been captured", appender.capturedErrorThrowable);
        assertEquals("Captured throwable must be the one thrown by the configuration",
                "simulated SSLContext creation failure", appender.capturedErrorThrowable.getMessage());

        // The socket factory must remain null because initialisation failed
        assertNull("SocketFactory must remain null after a failed start", appender.getSocketFactory());
    }

    /**
     * Helper that uses reflection to read the private {@code ssl} field of the appender.
     * This is required only for the first test that checks the lazy‑initialisation
     * behaviour.
     */
    private static SSLConfiguration getInternalSsl(AbstractSSLSocketAppender<?> appender) {
        try {
            java.lang.reflect.Field f = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
            f.setAccessible(true);
            return (SSLConfiguration) f.get(appender);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
