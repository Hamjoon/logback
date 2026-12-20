package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppenderTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing the protected behaviour.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<String> {
        @Override
        protected void postProcessEvent(String event) {
            // no‑op for tests
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // not needed for the tests we run
        }
    }

    /**
     * SSLConfiguration that deliberately throws an exception when a context
     * is requested.  This allows us to verify the error handling in
     * {@link AbstractSSLSocketAppender#start()}.
     */
    private static class FailingSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(SSLComponent component) throws Exception {
            throw new Exception("forced failure");
        }
    }

    /**
     * Verify that the default {@code SSLConfiguration} is created lazily and
     * that the same instance is returned on subsequent calls.
     */
    @Test
    public void testDefaultSslConfigurationIsCreatedLazily() {
        TestAppender appender = new TestAppender();

        // At this point no SSLConfiguration has been set
        SSLConfiguration firstCall = appender.getSsl();
        assertNotNull("Default SSLConfiguration should not be null", firstCall);

        // Subsequent calls must return the same instance (no new objects)
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent calls must return the same SSLConfiguration instance",
                firstCall, secondCall);
    }

    /**
     * Verify that a user supplied {@code SSLConfiguration} is stored and
     * returned unchanged.
     */
    @Test
    public void testSetAndGetSslConfiguration() {
        TestAppender appender = new TestAppender();

        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);

        assertSame("Getter must return the exact instance supplied via setter",
                custom, appender.getSsl());
    }

    /**
     * After a successful {@code start()}, the appender must be marked as
     * started and the socket factory must be an instance of
     * {@link ConfigurableSSLSocketFactory}.  In addition the
     * {@link SSLParametersConfiguration} created by the SSLConfiguration must
     * have the same {@link Context} as the appender.
     */
    @Test
    public void testStartInitialisesSocketFactoryAndContext() {
        TestAppender appender = new TestAppender();

        // Provide a real Context so that the internal status handling works
        Context context = new ContextBase();
        appender.setContext(context);

        // Ensure we are using the default SSLConfiguration (which should create a valid SSLContext)
        SSLConfiguration sslConfig = appender.getSsl();

        // Start the appender – this should initialise the socket factory
        appender.start();

        assertTrue("Appender should be started after a successful start()", appender.isStarted());

        SocketFactory sf = appender.getSocketFactory();
        assertNotNull("SocketFactory must not be null after start()", sf);
        assertTrue("SocketFactory must be an instance of ConfigurableSSLSocketFactory",
                sf instanceof ConfigurableSSLSocketFactory);

        // Verify that the SSLParametersConfiguration used by the factory
        // carries the same Context as the appender.
        SSLParametersConfiguration params = sslConfig.getParameters();
        assertSame("SSLParametersConfiguration must have the same Context as the appender",
                context, params.getContext());
    }

    /**
     * When the SSL configuration fails to create a context, the appender must
     * not become started and must leave the socket factory unset.
     */
    @Test
    public void testStartHandlesSslConfigurationException() {
        TestAppender appender = new TestAppender();

        // Use a context – it is not required for the failure scenario but keeps the
        // appender in a valid state.
        appender.setContext(new ContextBase());

        // Inject the failing configuration
        appender.setSsl(new FailingSSLConfiguration());

        // Attempt to start – the exception is caught internally
        appender.start();

        // The appender must not be marked as started
        assertFalse("Appender must not be started when SSL configuration fails", appender.isStarted());

        // The socket factory must remain null because creation never succeeded
        assertNull("SocketFactory must be null when start() fails", appender.getSocketFactory());
    }

    /**
     * The {@code getSocketFactory()} method should return {@code null} before
     * {@code start()} has been called.
     */
    @Test
    public void testGetSocketFactoryBeforeStartIsNull() {
        TestAppender appender = new TestAppender();
        assertNull("SocketFactory should be null before start()", appender.getSocketFactory());
    }
}
