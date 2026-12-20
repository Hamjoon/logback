package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link StatusListenerConfigHelper}.
 *
 * The tests use simple stub implementations of {@link Context} and {@link StatusManager}
 * because the real Logback implementations are not part of the allowed API list.
 *
 * All public methods of {@code StatusListenerConfigHelper} are exercised, including
 * normal flows, edge cases (empty/blank system property, unknown class name) and
 * the handling of the boolean result returned by {@link StatusManager#add(StatusListener)}.
 */
public class StatusListenerConfigHelperTest {

    /** System property key used by the helper */
    private static final String PROP_KEY = CoreConstants.STATUS_LISTENER_CLASS_KEY;

    private TestContext context;
    private TestStatusManager statusManager;

    @Before
    public void setUp() {
        statusManager = new TestStatusManager();
        context = new TestContext(statusManager);
        // ensure a clean environment for each test
        System.clearProperty(PROP_KEY);
    }

    @After
    public void tearDown() {
        System.clearProperty(PROP_KEY);
    }

    /* -----------------------------------------------------------
     *  Helper stub implementations
     * ----------------------------------------------------------- */

    /** Minimal {@link Context} implementation used by the tests */
    private static class TestContext implements Context {

        private final TestStatusManager statusManager;
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();

        TestContext(TestStatusManager statusManager) {
            this.statusManager = statusManager;
        }

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objects.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objects.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return properties.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }

        @Override
        public String getName() {
            return "test-context";
        }

        @Override
        public void setName(String name) {
            // no‑op for tests
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }

        @Override
        public ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /** Minimal {@link StatusManager} implementation that records added listeners */
    private static class TestStatusManager implements StatusManager {

        private final List<StatusListener> added = new ArrayList<>();
        private boolean addResult = true; // default: behave as if addition succeeded

        /** Allows a test to force {@link #add(StatusListener)} to return {@code false}. */
        void setAddResult(boolean result) {
            this.addResult = result;
        }

        List<StatusListener> getAddedListeners() {
            return Collections.unmodifiableList(added);
        }

        @Override
        public boolean add(StatusListener listener) {
            if (listener != null) {
                added.add(listener);
            }
            return addResult;
        }

        // The remaining methods of StatusManager are not required for the current tests.
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(StatusListener listener) {}
    }

    /** A dummy listener used to test dynamic class‑loading paths. */
    public static class DummyListener implements StatusListener, LifeCycle, ContextAware {

        private Context context;
        private boolean started = false;

        @Override
        public void addStatusEvent(Status status) {
            // no‑op
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void addStatus(Status status) {}

        @Override
        public void addInfo(String msg) {}

        @Override
        public void addInfo(String msg, Throwable ex) {}

        @Override
        public void addWarn(String msg) {}

        @Override
        public void addWarn(String msg, Throwable ex) {}

        @Override
        public void addError(String msg) {}

        @Override
        public void addError(String msg, Throwable ex) {}

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {}

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /* -----------------------------------------------------------
     *  Tests for installIfAsked(...)
     * ----------------------------------------------------------- */

    @Test
    public void installIfAsked_NoSystemProperty_NoListenerAdded() {
        // property is absent => helper must do nothing
        StatusListenerConfigHelper.installIfAsked(context);
        assertTrue(statusManager.getAddedListeners().isEmpty());
    }

    @Test
    public void installIfAsked_EmptySystemProperty_NoListenerAdded() {
        System.setProperty(PROP_KEY, "   "); // blank string
        StatusListenerConfigHelper.installIfAsked(context);
        assertTrue(statusManager.getAddedListeners().isEmpty());
    }

    @Test
    public void installIfAsked_StdoutKeyword_AddsOnConsoleListener() {
        System.setProperty(PROP_KEY, CoreConstants.STDOUT);
        StatusListenerConfigHelper.installIfAsked(context);

        List<StatusListener> added = statusManager.getAddedListeners();
        assertEquals(1, added.size());
        assertTrue(added.get(0) instanceof OnConsoleStatusListener);
        // OnConsoleStatusListener implements LifeCycle; it should have been started.
        assertTrue(((LifeCycle) added.get(0)).isStarted());
    }

    @Test
    public void installIfAsked_SysoutKeyword_IgnoresCaseAndAddsListener() {
        System.setProperty(PROP_KEY, "sYsOuT"); // mixed case
        StatusListenerConfigHelper.installIfAsked(context);

        List<StatusListener> added = statusManager.getAddedListeners();
        assertEquals(1, added.size());
        assertTrue(added.get(0) instanceof OnConsoleStatusListener);
        assertTrue(((LifeCycle) added.get(0)).isStarted());
    }

    @Test
    public void installIfAsked_ValidCustomClass_AddsAndStartsListener() throws Exception {
        // Use the fully‑qualified name of the inner DummyListener class
        String className = DummyListener.class.getName();
        System.setProperty(PROP_KEY, className);

        StatusListenerConfigHelper.installIfAsked(context);

        List<StatusListener> added = statusManager.getAddedListeners();
        assertEquals(1, added.size());
        assertTrue(added.get(0) instanceof DummyListener);
        DummyListener listener = (DummyListener) added.get(0);
        assertSame(context, listener.getContext());
        assertTrue(listener.isStarted());
    }

    @Test
    public void installIfAsked_InvalidClassName_DoesNotThrowAndAddsNothing() {
        System.setProperty(PROP_KEY, "non.existing.ClassName");
        // The helper catches the reflective exception and returns silently.
        StatusListenerConfigHelper.installIfAsked(context);
        assertTrue(statusManager.getAddedListeners().isEmpty());
    }

    /* -----------------------------------------------------------
     *  Tests for addOnConsoleListenerInstance(...)
     * ----------------------------------------------------------- */

    @Test
    public void addOnConsoleListenerInstance_ListenerAddedAndStarted() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, listener);

        List<StatusListener> added = statusManager.getAddedListeners();
        assertEquals(1, added.size());
        assertSame(listener, added.get(0));
        assertTrue(listener.isStarted());
        assertSame(context, listener.getContext());
    }

    @Test
    public void addOnConsoleListenerInstance_AddReturnsFalse_ListenerNotStarted() {
        // Force the status manager to report that the listener was NOT effectively added.
        statusManager.setAddResult(false);

        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, listener);

        List<StatusListener> added = statusManager.getAddedListeners();
        // Listener is still added to the manager (the helper adds it before checking the return value)
        assertEquals(1, added.size());
        assertSame(listener, added.get(0));
        // Because addResult was false, start() must NOT have been called.
        assertFalse(listener.isStarted());
    }

    /* -----------------------------------------------------------
     *  Direct tests of private helper logic via public entry points
     * ----------------------------------------------------------- */

    @Test
    public void installIfAsked_NullListenerFromCreateListenerPerClassName_IsIgnored() {
        // The class name "java.lang.String" does not implement StatusListener,
        // so createListenerPerClassName will throw a ClassCastException which is caught,
        // resulting in a null listener.
        System.setProperty(PROP_KEY, "java.lang.String");
        StatusListenerConfigHelper.installIfAsked(context);
        // No listener should be recorded.
        assertTrue(statusManager.getAddedListeners().isEmpty());
    }
}
