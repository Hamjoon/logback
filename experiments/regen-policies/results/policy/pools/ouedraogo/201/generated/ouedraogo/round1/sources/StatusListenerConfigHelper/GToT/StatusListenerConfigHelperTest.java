package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class StatusListenerConfigHelperTest {

    /*** -----------------------------------------------------------------
     *  Minimal stub implementations required for the tests
     *  ----------------------------------------------------------------- */

    /** Simple {@link StatusManager} that records added listeners. */
    private static class TestStatusManager implements StatusManager {

        private final List<StatusListener> listeners = new ArrayList<>();

        @Override
        public boolean add(StatusListener listener) {
            // In real Logback the manager can reject a listener; for our tests we always accept.
            listeners.add(listener);
            return true;
        }

        // The remaining methods of StatusManager are not needed for the current tests.
        @Override public void add(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int maxSize) { return Collections.emptyList(); }
        @Override public void reset() { }
        @Override public void clear() { }
        @Override public void addListener(StatusListener listener) { }
        @Override public boolean removeListener(StatusListener listener) { return false; }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg, Object... args) { }
        @Override public void addWarn(String msg, Object... args) { }
        @Override public void addError(String msg, Object... args) { }
    }

    /** Simple {@link Context} implementation that delegates to the stub {@link TestStatusManager}. */
    private static class TestContext implements Context {

        private final TestStatusManager statusManager = new TestStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name;

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }

        @Override public ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
        }

        @Override public ExecutorService getAlternateExecutorService() {
            return Executors.newSingleThreadExecutor();
        }

        @Override public void register(LifeCycle component) { /* no‑op for tests */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** A custom listener used to verify that the helper correctly sets the context,
     *  registers the listener and starts it when it implements {@link LifeCycle}. */
    public static class DummyListener implements StatusListener, LifeCycle, ContextAware {

        private boolean started = false;
        private Context context = null;

        // ----- LifeCycle -------------------------------------------------
        @Override public void start() { started = true; }

        @Override public void stop() { started = false; }

        @Override public boolean isStarted() { return started; }

        // ----- ContextAware -----------------------------------------------
        @Override public void setContext(Context context) { this.context = context; }

        @Override public Context getContext() { return context; }

        @Override public void addStatus(Status status) { }

        @Override public void addInfo(String msg) { }

        @Override public void addInfo(String msg, Throwable ex) { }

        @Override public void addWarn(String msg) { }

        @Override public void addWarn(String msg, Throwable ex) { }

        @Override public void addError(String msg) { }

        @Override public void addError(String msg, Throwable ex) { }

        // ----- StatusListener ----------------------------------------------
        @Override public void addStatusEvent(Status status) { }
    }

    private TestContext testContext;

    @Before
    public void setUp() {
        testContext = new TestContext();
    }

    @After
    public void tearDown() {
        // clear the system property that may have been set by a test
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    /*** -----------------------------------------------------------------
     *  Public method: installIfAsked(Context)
     *  ----------------------------------------------------------------- */

    @Test
    public void installIfAsked_NoSystemProperty_NoListenerAdded() {
        // No system property -> helper must do nothing
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
        StatusListenerConfigHelper.installIfAsked(testContext);
        assertTrue(((TestStatusManager) testContext.getStatusManager()).listeners.isEmpty());
    }

    @Test
    public void installIfAsked_EmptySystemProperty_NoListenerAdded() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "   ");
        StatusListenerConfigHelper.installIfAsked(testContext);
        assertTrue(((TestStatusManager) testContext.getStatusManager()).listeners.isEmpty());
    }

    @Test
    public void installIfAsked_StdoutString_InstallsOnConsoleListener() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "stdout");
        StatusListenerConfigHelper.installIfAsked(testContext);

        List<StatusListener> added = ((TestStatusManager) testContext.getStatusManager()).listeners;
        assertEquals(1, added.size());
        assertTrue(added.get(0) instanceof OnConsoleStatusListener);
    }

    @Test
    public void installIfAsked_SysoutString_InstallsOnConsoleListener() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.SYSOUT);
        StatusListenerConfigHelper.installIfAsked(testContext);

        List<StatusListener> added = ((TestStatusManager) testContext.getStatusManager()).listeners;
        assertEquals(1, added.size());
        assertTrue(added.get(0) instanceof OnConsoleStatusListener);
    }

    @Test
    public void installIfAsked_CustomListenerClass_InstallsAndStartsListener() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                DummyListener.class.getName());

        StatusListenerConfigHelper.installIfAsked(testContext);

        List<StatusListener> added = ((TestStatusManager) testContext.getStatusManager()).listeners;
        assertEquals(1, added.size());
        assertTrue(added.get(0) instanceof DummyListener);

        DummyListener listener = (DummyListener) added.get(0);
        // verify that the helper set the context and started the listener
        assertSame(testContext, listener.getContext());
        assertTrue(listener.isStarted());
    }

    @Test
    public void installIfAsked_NonExistentClass_NoListenerAdded() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                "non.existent.ClassName");

        StatusListenerConfigHelper.installIfAsked(testContext);

        List<StatusListener> added = ((TestStatusManager) testContext.getStatusManager()).listeners;
        // creation fails, listener is null, nothing is added
        assertTrue(added.isEmpty());
    }

    /*** -----------------------------------------------------------------
     *  Public method: addOnConsoleListenerInstance(Context, OnConsoleStatusListener)
     *  ----------------------------------------------------------------- */

    @Test
    public void addOnConsoleListenerInstance_RegistersListenerAndStartsIt() {
        OnConsoleStatusListener consoleListener = new OnConsoleStatusListener();

        // before invocation the listener should have no context and not be started
        assertNull(consoleListener.getContext());

        StatusListenerConfigHelper.addOnConsoleListenerInstance(testContext, consoleListener);

        // after invocation the listener must be attached to the context
        assertSame(testContext, consoleListener.getContext());

        // verify that the listener was added to the status manager
        List<StatusListener> added = ((TestStatusManager) testContext.getStatusManager()).listeners;
        assertEquals(1, added.size());
        assertSame(consoleListener, added.get(0));

        // OnConsoleStatusListener extends OnPrintStreamStatusListenerBase which implements LifeCycle,
        // therefore it should have been started.
        assertTrue(((LifeCycle) consoleListener).isStarted());
    }

    /*** -----------------------------------------------------------------
     *  Edge‑case / error handling tests for the private helpers (indirectly)
     *  ----------------------------------------------------------------- */

    @Test
    public void installIfAsked_NullListenerReturnedFromCreateListener_DoesNotThrow() {
        // Use a malformed class name that will cause OptionHelper.instantiateByClassName
        // to throw, which results in a null listener.
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "java.lang.String"); // not a StatusListener

        // The call must complete without NPE
        StatusListenerConfigHelper.installIfAsked(testContext);

        // No listener should be added
        assertTrue(((TestStatusManager) testContext.getStatusManager()).listeners.isEmpty());
    }
}
