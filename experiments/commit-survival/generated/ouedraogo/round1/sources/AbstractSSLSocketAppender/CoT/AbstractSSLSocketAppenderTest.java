package ch.qos.logback.core.net;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.net.ssl.SSLComponent;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Before;
import org.junit.Test;

import javax.net.SocketFactory;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractSSLSocketAppenderTest {

    /**
     * Minimal concrete implementation of the abstract class so that we can
     * instantiate it and expose the protected {@link AbstractSSLSocketAppender#getSocketFactory()}
     * method for verification.
     */
    private static class ConcreteSSLSocketAppender extends AbstractSSLSocketAppender<String> {
        private static final long serialVersionUID = 1L;

        // expose the protected getSocketFactory for tests
        SocketFactory getSocketFactoryPublic() {
            return super.getSocketFactory();
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for testing
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // not needed for these tests
            return null;
        }
    }

    private ConcreteSSLSocketAppender appender;
    private Context context;

    @Before
    public void setUp() {
        appender = new ConcreteSSLSocketAppender();
        context = new ContextBase();               // a concrete Context implementation
        appender.setContext(context);
    }

    /**
     * Verify that {@code getSsl()} lazily creates a default SSLConfiguration
     * instance and that repeated calls return the same object.
     */
    @Test
    public void testGetSslCreatesDefaultConfiguration() {
        // initially no SSLConfiguration set
        SSLConfiguration ssl1 = appender.getSsl();
        assertNotNull("Default SSLConfiguration should not be null", ssl1);
        SSLConfiguration ssl2 = appender.getSsl();
        assertSame("Subsequent calls should return the same SSLConfiguration instance", ssl1, ssl2);
    }

    /**
     * Verify that a user supplied SSLConfiguration is returned unchanged.
     */
    @Test
    public void testSetSslOverridesDefault() {
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        SSLConfiguration retrieved = appender.getSsl();
        assertSame("The SSLConfiguration set via setSsl should be returned", custom, retrieved);
    }

    /**
     * After a successful {@code start()}, the appender should be marked as started
     * and a {@link ConfigurableSSLSocketFactory} must be created.
     */
    @Test
    public void testStartInitialisesSocketFactory() {
        // start the appender – this should build the SSLContext and socket factory
        appender.start();

        assertTrue("Appender should be started after successful start()", appender.isStarted());

        SocketFactory sf = appender.getSocketFactoryPublic();
        assertNotNull("SocketFactory must be initialised", sf);
        assertThat(sf, instanceOf(ConfigurableSSLSocketFactory.class));
    }

    /**
     * Simulate a failure while creating the SSLContext. The appender must not
     * propagate the exception; instead it should record an error and stay
     * in the stopped state.
     */
    @Test
    public void testStartHandlesSslContextCreationException() {
        // Create a faulty SSLConfiguration that throws when createContext is called
        SSLConfiguration faulty = new SSLConfiguration() {
            private static final long serialVersionUID = 1L;
            @Override
            public javax.net.ssl.SSLContext createContext(SSLComponent component) throws Exception {
                throw new RuntimeException("simulated SSLContext creation failure");
            }
        };
        appender.setSsl(faulty);

        // Capture the status manager to inspect added error statuses
        StatusManager statusManager = context.getStatusManager();

        // Start the appender – the exception should be caught internally
        appender.start();

        // The appender must not be marked as started
        assertFalse("Appender should not be started when SSLContext creation fails", appender.isStarted());

        // Verify that an error status was added
        List<Status> errorStatuses = statusManager.getCopyOfStatusList();
        assertFalse("At least one status should have been recorded", errorStatuses.isEmpty());

        boolean foundError = errorStatuses.stream()
                .anyMatch(s -> s.getMessage().contains("simulated SSLContext creation failure"));
        assertTrue("An error status containing the exception message should be recorded", foundError);
    }

    /**
     * Edge case: explicitly set the SSL configuration to {@code null} and then
     * call {@code getSsl()}. The method must create a new default configuration
     * instead of returning {@code null}.
     */
    @Test
    public void testGetSslAfterExplicitNull() {
        appender.setSsl(null); // explicitly clear the configuration
        SSLConfiguration ssl = appender.getSsl();
        assertNotNull("getSsl() must create a default configuration when previous value was null", ssl);
    }
}
