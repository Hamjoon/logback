package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link AbstractSSLSocketAppender}.
 *
 * <p>This test class creates a concrete subclass of the abstract appender
 * (named {@code TestAppender}) so that the protected behaviours can be exercised.
 * Each public method of {@code AbstractSSLSocketAppender} is covered by at least one
 * test case that checks normal operation as well as an error path.</p>
 */
public class AbstractSSLSocketAppenderTest {

    /**
     * Minimal concrete implementation required to instantiate the abstract class.
     * The generic type is {@code String} – any type would work because the
     * implementation does not actually use the event data.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<String> {

        @Override
        protected void postProcessEvent(String event) {
            // No‑op – not needed for the tests.
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Simple transformer that returns the original string.
            return new PreSerializationTransformer<String>() {
                @Override
                public byte[] transform(String event) {
                    return event != null ? event.getBytes() : null;
                }
            };
        }
    }

    /**
     * A deliberately broken {@link SSLConfiguration} that throws an exception
     * when {@code createContext} is invoked.  This allows us to verify the
     * error‑handling branch in {@link AbstractSSLSocketAppender#start()}.
     */
    private static class BadSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object caller) throws Exception {
            throw new RuntimeException("simulated SSL context creation failure");
        }

        // The other methods of SSLConfiguration are inherited unchanged.
    }

    /**
     * Verify that {@link AbstractSSLSocketAppender#getSsl()} returns a default
     * {@link SSLConfiguration} instance when none has been supplied.
     */
    @Test
    public void testGetSslReturnsDefaultWhenUnset() {
        TestAppender appender = new TestAppender();

        // No SSL configuration has been set yet.
        SSLConfiguration sslConfig = appender.getSsl();

        assertNotNull("Default SSLConfiguration should be created", sslConfig);
        // The default configuration should contain a non‑null parameters object.
        SSLParametersConfiguration params = sslConfig.getParameters();
        assertNotNull("Parameters object of default SSLConfiguration must not be null", params);
    }

    /**
     * Verify that {@code setSsl(...)} stores the supplied configuration and that
     * {@code getSsl()} returns the same instance.
     */
    @Test
    public void testSetAndGetSslConfiguration() {
        TestAppender appender = new TestAppender();
        SSLConfiguration customConfig = new SSLConfiguration();

        appender.setSsl(customConfig);
        SSLConfiguration retrieved = appender.getSsl();

        assertSame("setSsl should store the exact instance supplied", customConfig, retrieved);
    }

    /**
     * Normal start‑up path:
     * <ul>
     *   <li>uses the default {@link SSLConfiguration}</li>
     *   <li>creates an {@link SSLContext}</li>
     *   <li>instantiates a {@link ConfigurableSSLSocketFactory}</li>
     *   <li>stores it internally so that {@link #getSocketFactory()} returns it.</li>
     * </ul>
     */
    @Test
    public void testStartCreatesConfigurableSocketFactory() throws NoSuchAlgorithmException {
        TestAppender appender = new TestAppender();

        // Ensure we are using the default SSL configuration (which should be valid).
        appender.start();

        SocketFactory sf = appender.getSocketFactory();

        assertNotNull("SocketFactory must be created after a successful start()", sf);
        assertTrue("SocketFactory should be an instance of ConfigurableSSLSocketFactory",
                sf instanceof ConfigurableSSLSocketFactory);
    }

    /**
     * Error‑handling path:
     * <p>When the SSL configuration cannot create an {@link SSLContext},
     * {@code start()} must catch the exception, invoke {@code addError},
     * and leave the internal {@code socketFactory} as {@code null}.</p>
     */
    @Test
    public void testStartHandlesSslConfigurationExceptionGracefully() {
        TestAppender appender = new TestAppender();

        // Inject a configuration that will throw an exception when createContext() is called.
        appender.setSsl(new BadSSLConfiguration());

        // The start method must not propagate the exception.
        appender.start();

        // Because the SSL context creation failed, no socket factory should be set.
        assertNull("SocketFactory must remain null after a failed start()", appender.getSocketFactory());

        // The appender should still be marked as started (the superclass sets the flag
        // before the SSL specific code).  This behaviour is defined by AbstractSocketAppender.
        assertTrue("Appender should still report as started even after SSL failure", appender.isStarted());
    }

    /**
     * Direct test of {@link AbstractSSLSocketAppender#getSocketFactory()} before
     * any start – it should return {@code null} because the factory is only created
     * during {@code start()}.
     */
    @Test
    public void testGetSocketFactoryBeforeStartIsNull() {
        TestAppender appender = new TestAppender();
        assertNull("SocketFactory must be null before start()", appender.getSocketFactory());
    }
}
