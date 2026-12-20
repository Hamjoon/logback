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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusListenerConfigHelperTest {

    /** -----------------------------------------------------------------------
     *  Simple in‑memory implementation of {@link StatusManager} used only for the
     *  tests.  It records the listeners added via {@code add(StatusListener)} and
     *  always returns {@code true} the first time a listener is added.
     * ----------------------------------------------------------------------- */
    private static class TestStatusManager implements StatusManager {

        private final List<StatusListener> listeners = new ArrayList<>();

        @Override
        public boolean add(StatusListener listener) {
            // mimic the real implementation: return true if the listener was not
            // already present, false otherwise.
            if (listeners.contains(listener)) {
                return false;
            }
            listeners.add(listener);
            return true;
        }

        // The remaining methods of StatusManager are irrelevant for the current
        // test suite – they are supplied only to satisfy the interface contract.
        @Override public void add(Status status) { }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int filter) { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void addStatusEvent(Status status) { }
    }

    /** -----------------------------------------------------------------------
     *  Minimal {@link Context} implementation required for the tests.
     * ----------------------------------------------------------------------- */
    private static class TestContext implements Context {

        private final TestStatusManager statusManager = new TestStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }
        @Override public ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
        }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** -----------------------------------------------------------------------
     *  A dummy listener that implements {@link StatusListener}, {@link LifeCycle}
     *  and {@link ContextAware}.  It records whether {@code setContext} and
     *  {@code start} have been invoked – this allows us to verify the behaviour
     *  of the private helper methods indirectly.
     * ----------------------------------------------------------------------- */
    public static class DummyListener implements StatusListener, LifeCycle, ContextAware {

        private boolean started = false;
        private boolean contextSet = false;
        private Context receivedContext = null;

        @Override public void addStatusEvent(Status status) { /* no‑op */ }

        // LifeCycle -----------------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        // ContextAware --------------------------------------------------------
        @Override public void setContext(Context context) {
            this.contextSet = true;
            this.receivedContext = context;
        }
        @Override public Context getContext() { return receivedContext; }
        @Override public void addStatus(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }

        // helpers for assertions ---------------------------------------------
        public boolean isStartedCalled() { return started; }
        public boolean isContextSet() { return contextSet; }
    }

    private TestContext context;

    @Before
    public void setUp() {
        context = new TestContext();
    }

    @After
    public void tearDown() {
        // clean the system property that may have been set by a test
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    /** ---------------------------------------------------------------
     *  1.  installIfAsked – when the system property is set to "sysout"
     *      (case‑insensitive) the helper must create an {@link OnConsoleStatusListener},
     *      add it to the status manager and start it.
     * --------------------------------------------------------------- */
    @Test
    public void installIfAsked_WithSysoutAddsConsoleListener() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "SysOut");

        StatusListenerConfigHelper.installIfAsked(context);

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertThat(sm.listeners, hasSize(1));
        assertThat(sm.listeners.get(0), instanceOf(OnConsoleStatusListener.class));

        // OnConsoleStatusListener implements LifeCycle – verify that start() was called.
        OnConsoleStatusListener consoleListener = (OnConsoleStatusListener) sm.listeners.get(0);
        assertTrue(((LifeCycle) consoleListener).isStarted());
    }

    /** ---------------------------------------------------------------
     *  2.  installIfAsked – when the property is missing or empty,
     *      no listener must be added.
     * --------------------------------------------------------------- */
    @Test
    public void installIfAsked_WithNoPropertyAddsNothing() {
        // property is not set
        StatusListenerConfigHelper.installIfAsked(context);

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertTrue(sm.listeners.isEmpty());
    }

    /** ---------------------------------------------------------------
     *  3.  addOnConsoleListenerInstance – the explicit utility method must
     *      set the context, add the listener and start it.
     * --------------------------------------------------------------- */
    @Test
    public void addOnConsoleListenerInstance_RegistersAndStarts() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, listener);

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertThat(sm.listeners, hasSize(1));
        assertSame(listener, sm.listeners.get(0));

        // verify that the listener was started
        assertTrue(((LifeCycle) listener).isStarted());
    }

    /** ---------------------------------------------------------------
     *  4.  installIfAsked – using a fully‑qualified custom listener class name.
     *      The helper should instantiate the class, inject the context,
     *      add it to the manager and start it (because it implements LifeCycle).
     * --------------------------------------------------------------- */
    @Test
    public void installIfAsked_WithCustomListenerInstantiatesAndStarts() {
        String fqcn = DummyListener.class.getName();
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, fqcn);

        StatusListenerConfigHelper.installIfAsked(context);

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertThat(sm.listeners, hasSize(1));
        assertThat(sm.listeners.get(0), instanceOf(DummyListener.class));

        DummyListener dl = (DummyListener) sm.listeners.get(0);
        assertTrue(dl.isContextSet());
        assertSame(context, dl.getContext());
        assertTrue(dl.isStartedCalled());
    }

    /** ---------------------------------------------------------------
     *  5.  installIfAsked – with a non‑existent class name.  The helper
     *      should swallow the exception and not add any listener.
     * --------------------------------------------------------------- */
    @Test
    public void installIfAsked_WithInvalidClassNameDoesNotAddListener() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "non.existent.ClassName");

        StatusListenerConfigHelper.installIfAsked(context);

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        // No listener should have been added because creation failed.
        assertTrue(sm.listeners.isEmpty());
    }

    /** ---------------------------------------------------------------
     *  6.  installIfAsked – verify that the "stdout" alias works exactly like
     *      "sysout".  This also checks case‑insensitivity.
     * --------------------------------------------------------------- */
    @Test
    public void installIfAsked_WithStdoutAliasAddsConsoleListener() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "STDout");

        StatusListenerConfigHelper.installIfAsked(context);

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertThat(sm.listeners, hasSize(1));
        assertThat(sm.listeners.get(0), instanceOf(OnConsoleStatusListener.class));
    }
}
