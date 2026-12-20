package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link AbstractSSLSocketAppender}.
 *
 * <p>The tests cover the public API of the class and the
 * interaction with the default {@link SSLConfiguration}.  A tiny concrete
 * implementation of the abstract class is created inside the test file so
 * that the protected methods can be exercised without using any external
 * mocking framework.</p>
 */
public class AbstractSSLSocketAppenderTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing.  The generic type is {@code String} because it
     * does not need any special behaviour.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<String> {
        @Override
        protected void postProcessEvent(String event) {
            // no‑op – not needed for these tests
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // not used in the tests
        }
    }

    /**
     * A deliberately broken {@link SSLConfiguration} that throws an
     * exception when {@code createContext(..)} is called.  This allows us
     * to verify the error handling path in {@link AbstractSSLSocketAppender#start()}.
     */
    private static class FailingSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object component) throws Exception {
            throw new Exception("forced failure for testing");
        }
    }

    /**
     * Verify that {@code getSsl()} returns a non‑null default configuration
     * when no configuration has been set, and that the same instance is
     * returned on subsequent calls.
     */
    @Test
    public void getSsl_returnsDefaultWhenUnset() {
        TestAppender appender = new TestAppender();

        // first call – should create a default instance
        SSLConfiguration cfg1 = appender.getSsl();
        assertNotNull("Default SSLConfiguration should not be null", cfg1);
        assertTrue("Default configuration must be an instance of SSLConfiguration",
                cfg1 instanceof SSLConfiguration);

        // second call – must return the same object (no new allocation)
        SSLConfiguration cfg2 = appender.getSsl();
        assertSame("Subsequent calls must return the same SSLConfiguration instance", cfg1, cfg2);
    }

    /**
     * Verify that a custom {@link SSLConfiguration} set via {@code setSsl(..)}
     * is returned unchanged by {@code getSsl()}.
     */
    @Test
    public void setSsl_overwritesDefaultConfiguration() {
        TestAppender appender = new TestAppender();

        SSLConfiguration custom = new SSLConfiguration();
        SSLParametersConfiguration params = new SSLParametersConfiguration();
        custom.setParameters(params);

        appender.setSsl(custom);
        SSLConfiguration retrieved = appender.getSsl();

        assertSame("The configuration set via setSsl must be returned by getSsl", custom, retrieved);
    }

    /**
     * Successful start scenario:
     * <ul>
     *   <li>uses the default {@link SSLConfiguration}</li>
     *   <li>expects {@link AbstractSSLSocketAppender#start()} to create a
     *       {@link ConfigurableSSLSocketFactory}</li>
     *   <li>verifies that the appender is marked as started</li>
     * </ul>
     */
    @Test
    public void start_createsSocketFactoryAndMarksAppenderStarted() {
        TestAppender appender = new TestAppender();

        // The appender does not need a remote host for the purpose of this test
        // – we are only interested in the SSL initialisation logic.
        appender.start();

        // After a successful start the appender must be in the started state
        assertTrue("Appender should be marked as started after a successful start()", appender.isStarted());

        // The protected factory should now be a ConfigurableSSLSocketFactory
        SocketFactory sf = appender.getSocketFactory();
        assertNotNull("SocketFactory must have been created", sf);
        assertTrue("SocketFactory must be an instance of ConfigurableSSLSocketFactory",
                sf instanceof ConfigurableSSLSocketFactory);
    }

    /**
     * Error scenario:
     * <p>Using a {@link SSLConfiguration} that throws an exception during
     * {@code createContext(..)} must be caught by {@code start()}.
     * The appender must remain not‑started and the socket factory must stay {@code null}.</p>
     */
    @Test
    public void start_withFailingSslConfigurationDoesNotStartAppender() {
        TestAppender appender = new TestAppender();

        // Inject the failing configuration
        appender.setSsl(new FailingSSLConfiguration());

        // The call must not propagate the exception
        appender.start();

        // The appender should not be marked as started
        assertFalse("Appender must not be started when SSL configuration fails", appender.isStarted());

        // No socket factory should have been created
        assertNull("SocketFactory must remain null after a failed start()", appender.getSocketFactory());
    }

    /**
     * Edge case: calling {@code setSsl(null)} should reset the internal
     * configuration so that the next call to {@code getSsl()} returns a fresh
     * default instance.
     */
    @Test
    public void setSsl_nullResetsConfigurationToDefault() {
        TestAppender appender = new TestAppender();

        // Set a custom configuration first
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame("Custom configuration should be stored", custom, appender.getSsl());

        // Reset to null
        appender.setSsl(null);

        // Now getSsl must return a new default instance, not the previous one
        SSLConfiguration afterReset = appender.getSsl();
        assertNotNull("After resetting, getSsl must return a non‑null configuration", afterReset);
        assertNotSame("After resetting, the configuration must be a new instance", custom, afterReset);
    }
}
