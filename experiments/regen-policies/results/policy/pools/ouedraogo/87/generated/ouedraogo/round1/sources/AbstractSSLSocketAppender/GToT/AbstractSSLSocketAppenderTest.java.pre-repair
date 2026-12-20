package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppenderTest {

    /**
     * Minimal concrete implementation of the abstract class so that we can
     * instantiate it and invoke the protected members.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<String> {
        @Override
        protected void postProcessEvent(String event) {
            // no‑op for testing
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // not needed for the tests that exercise start/SSL handling
        }

        @Override
        protected void append(String event) {
            // no‑op for testing
        }
    }

    /**
     * SSLConfiguration subclass that forces an exception when a context is
     * created. Used to verify that {@code AbstractSSLSocketAppender.start()}
     * correctly handles failures.
     */
    private static class FailingSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(SSLComponent component) throws Exception {
            throw new Exception("forced SSL context creation failure");
        }
    }

    /**
     * Verify that {@code getSsl()} returns a non‑null default configuration
     * when none has been set.
     */
    @Test
    public void getSsl_returnsDefaultConfigurationWhenUnset() {
        TestAppender appender = new TestAppender();
        SSLConfiguration sslConfig = appender.getSsl();
        assertNotNull("Default SSLConfiguration should be created", sslConfig);
    }

    /**
     * Verify that {@code setSsl()} stores the supplied configuration and that
     * subsequent {@code getSsl()} calls return the same instance.
     */
    @Test
    public void setSsl_storesProvidedConfiguration() {
        TestAppender appender = new TestAppender();
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame("The SSLConfiguration set should be returned by getSsl()", custom, appender.getSsl());
    }

    /**
     * Normal start‑up: a valid SSL configuration should result in a
     * {@link ConfigurableSSLSocketFactory} being created and the appender being
     * marked as started.
     */
    @Test
    public void start_initialisesSocketFactoryAndMarksStarted() {
        TestAppender appender = new TestAppender();
        // Use the default SSLConfiguration – it should be able to create a
        // default SSLContext without any external configuration.
        appender.start();

        // The socket factory must be a ConfigurableSSLSocketFactory
        SocketFactory sf = appender.getSocketFactory();
        assertNotNull("SocketFactory should be initialised after start()", sf);
        assertTrue("SocketFactory should be an instance of ConfigurableSSLSocketFactory",
                sf instanceof ConfigurableSSLSocketFactory);

        // The appender should report that it is started (super.start() is called)
        assertTrue("Appender should be started after successful start()", appender.isStarted());
    }

    /**
     * When SSL context creation fails, {@code start()} must swallow the exception,
     * leave the socket factory as {@code null}, and the appender must not be
     * marked as started.
     */
    @Test
    public void start_whenSslContextCreationFails_handlesExceptionGracefully() {
        TestAppender appender = new TestAppender();
        appender.setSsl(new FailingSSLConfiguration());

        // The start method should catch the exception internally.
        appender.start();

        // No socket factory should have been created.
        assertNull("SocketFactory must remain null after failure", appender.getSocketFactory());

        // The appender must not be marked as started because super.start()
        // is not reached when an exception occurs.
        assertFalse("Appender must not be started after SSL failure", appender.isStarted());
    }

    /**
     * Verify that multiple calls to {@code getSsl()} always return the same
     * instance (i.e., the default is cached after the first call).
     */
    @Test
    public void getSsl_multipleCallsReturnSameInstance() {
        TestAppender appender = new TestAppender();
        SSLConfiguration firstCall = appender.getSsl();
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent getSsl() calls should return the cached instance",
                firstCall, secondCall);
    }
}
