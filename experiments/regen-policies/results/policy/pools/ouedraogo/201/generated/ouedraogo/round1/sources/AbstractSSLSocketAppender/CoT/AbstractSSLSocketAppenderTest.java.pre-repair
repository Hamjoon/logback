package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import javax.net.SocketFactory;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractSSLSocketAppender}.
 *
 * The abstract class is exercised through a minimal concrete subclass
 * defined inside the test class.
 */
public class AbstractSSLSocketAppenderTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing.  The generic type is {@code String} and the
     * abstract methods are implemented with no‑op behaviour.
     */
    private static class TestSSLSocketAppender extends AbstractSSLSocketAppender<String> {

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for testing
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // simple transformer that returns the event unchanged
            return new PreSerializationTransformer<String>() {
                @Override
                public byte[] serialize(String event) {
                    return event == null ? null : event.getBytes();
                }
            };
        }
    }

    /**
     * Helper method to create a fresh appender with a default Context.
     */
    private TestSSLSocketAppender createAppender() {
        TestSSLSocketAppender appender = new TestSSLSocketAppender();
        Context ctx = new ContextBase();
        appender.setContext(ctx);
        return appender;
    }

    // -----------------------------------------------------------------------
    //  Public method list (as required by the task)
    // -----------------------------------------------------------------------
    //
    // 1. public void start()
    // 2. public SSLConfiguration getSsl()
    // 3. public void setSsl(SSLConfiguration ssl)
    //
    // -----------------------------------------------------------------------

    /**
     * Verify that {@code getSsl()} returns a non‑null default configuration
     * when no SSL configuration has been set.
     */
    @Test
    public void testGetSslReturnsDefaultWhenUnset() {
        TestSSLSocketAppender appender = createAppender();

        // No explicit call to setSsl – internal field should be null
        SSLConfiguration cfg = appender.getSsl();

        assertNotNull("Default SSLConfiguration should be created", cfg);
    }

    /**
     * Verify that {@code setSsl()} stores the supplied configuration and that
     * {@code getSsl()} returns the same instance.
     */
    @Test
    public void testSetAndGetSsl() {
        TestSSLSocketAppender appender = createAppender();

        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);

        SSLConfiguration retrieved = appender.getSsl();
        assertSame("Retrieved configuration should be the same instance set earlier", custom, retrieved);
    }

    /**
     * Verify that calling {@code setSsl(null)} clears the internal reference,
     * causing {@code getSsl()} to lazily create a default configuration on the
     * next call.
     */
    @Test
    public void testSetSslNullResetsToDefault() {
        TestSSLSocketAppender appender = createAppender();

        // set a custom config first
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame(custom, appender.getSsl());

        // now set null
        appender.setSsl(null);

        // next call should return a *new* default instance, not the previous one
        SSLConfiguration afterReset = appender.getSsl();
        assertNotNull(afterReset);
        assertNotSame(custom, afterReset);
    }

    /**
     * Normal start sequence – a valid SSL configuration should result in a
     * {@link ConfigurableSSLSocketFactory} being created and the appender
     * becoming started.
     */
    @Test
    public void testStartCreatesSocketFactory() throws NoSuchAlgorithmException {
        TestSSLSocketAppender appender = createAppender();

        // Use the default SSLConfiguration (which internally creates a default SSLContext)
        appender.start();

        assertTrue("Appender should be started after successful start()", appender.isStarted());

        SocketFactory factory = appender.getSocketFactory();
        assertNotNull("SocketFactory must be created", factory);
        assertTrue("Factory should be an instance of ConfigurableSSLSocketFactory",
                factory instanceof ConfigurableSSLSocketFactory);
    }

    /**
     * Edge case – SSLConfiguration that throws an exception during context
     * creation.  The appender must catch the exception, not start, and leave
     * the socket factory as {@code null}.
     */
    @Test
    public void testStartHandlesSslConfigurationException() {
        TestSSLSocketAppender appender = createAppender();

        // Create a faulty SSLConfiguration that throws on createContext()
        SSLConfiguration faulty = new SSLConfiguration() {
            @Override
            public SSLContext createContext(org.apache.commons.logging.Log log) {
                throw new RuntimeException("forced failure");
            }
        };
        appender.setSsl(faulty);

        appender.start();

        // The appender should *not* be marked as started because the exception was caught
        assertFalse("Appender must not be started after SSL configuration failure", appender.isStarted());

        // SocketFactory must remain null
        assertNull("SocketFactory must be null when start fails", appender.getSocketFactory());
    }

    /**
     * Verify that {@code getSocketFactory()} returns {@code null} before the
     * appender has been started.
     */
    @Test
    public void testGetSocketFactoryBeforeStart() {
        TestSSLSocketAppender appender = createAppender();

        assertNull("SocketFactory should be null before start()", appender.getSocketFactory());
    }
}
