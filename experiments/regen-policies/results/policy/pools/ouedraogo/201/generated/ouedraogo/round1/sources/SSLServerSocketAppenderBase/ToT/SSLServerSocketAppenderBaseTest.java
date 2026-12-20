package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.PreSerializationTransformer;


import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;
import java.util.List;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBaseTest {

    /**
     * Minimal concrete implementation of the abstract base class so that we can
     * instantiate it and exercise the protected behaviour.
     */
    private static class DummyAppender extends SSLServerSocketAppenderBase<String> {
        @Override
        protected void postProcessEvent(String event) {
            // no‑op for testing
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // not needed for the tests
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(java.net.ServerSocket socket) {
            return null; // not needed for the tests
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                      java.util.concurrent.Executor executor) {
            return null; // not needed for the tests
        }

        /** expose the protected factory for assertions */
        ServerSocketFactory exposeFactory() {
            return getServerSocketFactory();
        }
    }

    /**
     * SSLConfiguration that returns a working SSLContext (the default JVM one).
     */
    private static class WorkingSSLConfiguration extends SSLConfiguration {
        private final SSLParametersConfiguration parameters = new SSLParametersConfiguration();

        @Override
        public SSLParametersConfiguration getParameters() {
            return parameters;
        }

        @Override
        public SSLContext createContext(Object component) throws Exception {
            // Use the default SSLContext – it is always available and does not require a keystore.
            return SSLContext.getDefault();
        }
    }

    /**
     * SSLConfiguration that deliberately throws an exception when a context is
     * requested, allowing us to test the error handling path in {@link SSLServerSocketAppenderBase#start()}.
     */
    private static class FailingSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLParametersConfiguration getParameters() {
            return new SSLParametersConfiguration();
        }

        @Override
        public SSLContext createContext(Object component) throws Exception {
            throw new RuntimeException("simulated context creation failure");
        }
    }

    /* --------------------------------------------------------------
     *  Test getSsl() – default creation and subsequent reuse
     * -------------------------------------------------------------- */
    @Test
    public void getSsl_returnsDefaultWhenNotSet_andIsSingleton() {
        DummyAppender appender = new DummyAppender();
        // No explicit SSL configuration set yet
        SSLConfiguration firstCall = appender.getSsl();
        assertNotNull("Default SSLConfiguration should be created", firstCall);
        assertTrue("Returned object must be an instance of SSLConfiguration", firstCall instanceof SSLConfiguration);

        // Subsequent calls must return the same instance (no re‑creation)
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent getSsl() calls should return the same instance", firstCall, secondCall);
    }

    /* --------------------------------------------------------------
     *  Test setSsl() – explicit assignment
     * -------------------------------------------------------------- */
    @Test
    public void setSsl_assignsProvidedConfiguration() {
        DummyAppender appender = new DummyAppender();
        SSLConfiguration custom = new WorkingSSLConfiguration();

        appender.setSsl(custom);
        SSLConfiguration retrieved = appender.getSsl();

        assertSame("setSsl should store the exact instance supplied", custom, retrieved);
    }

    /* --------------------------------------------------------------
     *  Test start() – happy path: socketFactory is created and appender starts
     * -------------------------------------------------------------- */
    @Test
    public void start_initialisesSocketFactory_andMarksAppenderStarted() {
        DummyAppender appender = new DummyAppender();
        appender.setContext(new ContextBase());               // required for status handling
        appender.setSsl(new WorkingSSLConfiguration());      // use a configuration that works

        // Act
        appender.start();

        // Verify that the appender reports started
        assertTrue("Appender should be started after successful start()", appender.isStarted());

        // Verify that the socket factory is the expected configurable wrapper
        ServerSocketFactory factory = appender.exposeFactory();
        assertNotNull("SocketFactory must not be null after start()", factory);
        assertTrue("SocketFactory should be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);
    }

    /* --------------------------------------------------------------
     *  Test start() – error path: SSLContext creation failure is handled
     * -------------------------------------------------------------- */
    @Test
    public void start_whenSslContextCreationFails_addsErrorAndDoesNotStart() {
        DummyAppender appender = new DummyAppender();
        appender.setContext(new ContextBase());
        appender.setSsl(new FailingSSLConfiguration());

        // Act
        appender.start();

        // The appender must not be marked as started because super.start() is never reached
        assertFalse("Appender must not be started when SSLContext creation fails", appender.isStarted());

        // The error must have been recorded in the status manager
        StatusManager sm = appender.getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList(); // StatusManager provides this method in Logback
        assertFalse("At least one status should have been recorded", errors.isEmpty());

        boolean containsError = errors.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertTrue("A status with ERROR level should have been added", containsError);
    }
}
