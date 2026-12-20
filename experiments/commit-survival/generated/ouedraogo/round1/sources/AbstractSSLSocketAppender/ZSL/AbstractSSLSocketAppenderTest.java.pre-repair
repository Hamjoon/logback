package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import java.net.SocketFactory;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppenderTest {

    /**
     * Minimal concrete implementation of the abstract class so that we can
     * instantiate it and invoke the protected methods.
     */
    private static class TestSSLSocketAppender extends AbstractSSLSocketAppender<String> {
        @Override
        protected void postProcessEvent(String event) {
            // no‑op for testing
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // not needed for the tests we run
        }
    }

    /**
     * SSLConfiguration that deliberately throws an exception when a context
     * is requested.  Used to verify that {@code start()} records an error and
     * does not mark the appender as started.
     */
    private static class FailingSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object component) throws Exception {
            throw new Exception("forced failure for test");
        }
    }

    @Test
    public void getSsl_returnsDefaultWhenNotSet() {
        TestSSLSocketAppender appender = new TestSSLSocketAppender();
        SSLConfiguration sslConfig = appender.getSsl();
        assertNotNull("Default SSLConfiguration should never be null", sslConfig);
        // The default configuration must be a fresh instance each call only the
        // first time; subsequent calls return the same instance.
        assertSame("Subsequent calls should return the same instance", sslConfig, appender.getSsl());
    }

    @Test
    public void setSsl_andGetSsl_workCorrectly() {
        TestSSLSocketAppender appender = new TestSSLSocketAppender();
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame("Getter must return the instance that was set", custom, appender.getSsl());
    }

    @Test
    public void start_initializesSocketFactory_andMarksAppenderStarted() throws Exception {
        TestSSLSocketAppender appender = new TestSSLSocketAppender();

        // No custom SSL configuration – the default one will create a real SSLContext.
        appender.start();

        assertTrue("Appender should be marked as started after successful start()", appender.isStarted());

        SocketFactory sf = appender.getSocketFactory();
        assertNotNull("SocketFactory must be initialised after start()", sf);
        assertTrue("SocketFactory must be an instance of ConfigurableSSLSocketFactory",
                sf instanceof ConfigurableSSLSocketFactory);
    }

    @Test
    public void start_whenSslConfigurationFails_recordsError_andDoesNotStart() {
        TestSSLSocketAppender appender = new TestSSLSocketAppender();
        appender.setSsl(new FailingSSLConfiguration());

        appender.start();

        // Because the SSL configuration threw, super.start() is never invoked,
        // therefore the appender must not be considered started.
        assertFalse("Appender must not be started when SSL configuration fails", appender.isStarted());

        // The socket factory should remain null.
        assertNull("SocketFactory must stay null when start fails", appender.getSocketFactory());

        // The error should have been recorded via addError.  The StatusManager is
        // reachable through the ContextAwareBase; when no context is set it
        // creates an internal SimpleStatusManager that we can query.
        // Unfortunately the concrete type of the manager is not part of the
        // public API, but we can verify that at least one error status exists.
        boolean hasError = appender.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(status -> status.getLevel() == ch.qos.logback.core.status.Status.ERROR);
        assertTrue("An error status must have been added when SSL configuration fails", hasError);
    }
}
