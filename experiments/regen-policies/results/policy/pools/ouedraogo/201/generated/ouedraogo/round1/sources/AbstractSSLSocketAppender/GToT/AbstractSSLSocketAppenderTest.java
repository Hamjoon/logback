package ch.qos.logback.core.net;
import ch.qos.logback.core.spi.PreSerializationTransformer;


import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractSSLSocketAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API of the class (getSsl, setSsl, start, getSocketFactory).</li>
 *   <li>Default‑construction behaviour of {@code getSsl()}.</li>
 *   <li>Correct handling of a normal SSL configuration (a {@link ConfigurableSSLSocketFactory}
 *       must be created after {@code start()}).</li>
 *   <li>Graceful handling when the SSL configuration cannot produce an {@link SSLContext}
 *       (the appender must not crash and must keep the socket factory {@code null}).</li>
 *   <li>Idempotent start – calling {@code start()} more than once must not replace the
 *       already created factory.</li>
 * </ul>
 *
 * No external mocking framework is used; concrete subclasses are created only to
 * fulfil the abstract contract of {@link AbstractSSLSocketAppender}.
 */
public class AbstractSSLSocketAppenderTest {

    /** A tiny concrete implementation used only for testing. */
    private static class TestAppender extends AbstractSSLSocketAppender<String> {
        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing required for tests.
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // Not needed for the current test suite.
        }

        /** Expose the protected {@code getSocketFactory()} for assertions. */
        public SocketFactory exposeSocketFactory() {
            return super.getSocketFactory();
        }
    }

    /** Simple {@link Context} implementation that records errors via a {@link StatusManager}. */
    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void addInstanceListener(ch.qos.logback.core.spi.InstanceListener listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.InstanceListener listener) {}
        @Override public void addListener(ch.qos.logback.core.spi.ListenerBase listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.ListenerBase listener) {}
    }

    /** Very small {@link StatusManager} that just stores the received {@link Status} objects. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
    }

    /** SSLConfiguration that returns a pre‑initialised {@link SSLContext}. */
    private static class FixedSSLConfiguration extends SSLConfiguration {
        private final SSLContext fixedContext;

        FixedSSLConfiguration(SSLContext ctx) {
            this.fixedContext = ctx;
        }

        @Override
        public SSLContext createContext(Object appender) {
            // In the real library the method signature is `createContext(Object)`.
            // For the test we simply return the supplied context.
            return fixedContext;
        }
    }

    /** SSLConfiguration that deliberately throws an exception when a context is requested. */
    private static class FailingSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object appender) {
            throw new RuntimeException("simulated SSL context creation failure");
        }
    }

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
        appender.setContext(new TestContext()); // ensures addError() works without NPE
    }

    /** --------------------------------------------------------------------- *
     *  PUBLIC METHOD: getSsl()
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetSslCreatesDefaultWhenNull() {
        // Initially the internal ssl field is null.
        SSLConfiguration firstCall = appender.getSsl();
        assertNotNull("getSsl() must never return null", firstCall);
        // Subsequent calls must return the *same* instance.
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent getSsl() calls must return the same instance", firstCall, secondCall);
    }

    /** --------------------------------------------------------------------- *
     *  PUBLIC METHOD: setSsl(SSLConfiguration)
     *  --------------------------------------------------------------------- */
    @Test
    public void testSetSslOverridesExistingConfiguration() {
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame("After setSsl(), getSsl() must return the supplied instance", custom, appender.getSsl());
    }

    /** --------------------------------------------------------------------- *
     *  PUBLIC METHOD: start()
     *  --------------------------------------------------------------------- */
    @Test
    public void testStartCreatesConfigurableSocketFactory() throws Exception {
        // Prepare a deterministic SSLContext (TLS, no keystore needed for the test).
        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(null, null, null);

        // Inject a configuration that returns the prepared context.
        appender.setSsl(new FixedSSLConfiguration(ctx));

        // Call start – this should initialise the socketFactory.
        appender.start();

        SocketFactory factory = appender.exposeSocketFactory();
        assertNotNull("SocketFactory must be initialised after successful start()", factory);
        assertTrue("Factory must be a ConfigurableSSLSocketFactory",
                factory instanceof ConfigurableSSLSocketFactory);
    }

    @Test
    public void testStartWhenSslConfigurationFailsLeavesFactoryNull() {
        // Use a configuration that throws an exception while creating the SSLContext.
        appender.setSsl(new FailingSSLConfiguration());

        // start() must swallow the exception and not propagate it.
        appender.start();

        SocketFactory factory = appender.exposeSocketFactory();
        assertNull("SocketFactory must remain null when SSL configuration fails", factory);
        // Optionally inspect the status manager for an error entry (not required for the core test).
    }

    @Test
    public void testStartIsIdempotent() throws Exception {
        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(null, null, null);
        appender.setSsl(new FixedSSLConfiguration(ctx));

        appender.start();
        SocketFactory firstFactory = appender.exposeSocketFactory();
        assertNotNull(firstFactory);

        // Second invocation of start() must not replace the already created factory.
        appender.start();
        SocketFactory secondFactory = appender.exposeSocketFactory();
        assertSame("Factory instance must stay the same after a second start()", firstFactory, secondFactory);
    }

    /** --------------------------------------------------------------------- *
     *  PROTECTED METHOD: getSocketFactory()
     *  (exposed via TestAppender.exposeSocketFactory())
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetSocketFactoryReturnsNullBeforeStart() {
        assertNull("Before start(), socketFactory must be null", appender.exposeSocketFactory());
    }
}
