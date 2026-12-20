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

public class StatusListenerConfigHelperTest {

    /** Simple in‑memory implementation of {@link StatusManager}. */
    private static class InMemoryStatusManager implements StatusManager {
        private final List<StatusListener> listeners = new ArrayList<>();

        @Override
        public boolean add(StatusListener listener) {
            // mimic the real contract: return true if the listener was not already added
            if (!listeners.contains(listener)) {
                listeners.add(listener);
                return true;
            }
            return false;
        }

        // The remaining methods of StatusManager are not needed for these tests.
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(StatusListener listener, int threshold) {}
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() {}
    }

    /** Minimal {@link Context} implementation used only for the tests. */
    private static class SimpleContext implements Context {
        private final InMemoryStatusManager statusManager = new InMemoryStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return "test-context"; }

        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public Object getConfigurationLock() { return this; }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }

        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // PropertyContainer default methods are sufficient for the test.
    }

    /** Test listener that records the interactions performed by {@link StatusListenerConfigHelper}. */
    public static class TestListener implements StatusListener, ContextAware, LifeCycle {
        private Context context;
        private boolean started = false;

        // ----- StatusListener -------------------------------------------------
        @Override public void addStatusEvent(Status status) { /* no‑op */ }

        // ----- ContextAware ---------------------------------------------------
        @Override public void setContext(Context context) { this.context = context; }

        @Override public Context getContext() { return context; }

        @Override public void addStatus(Status status) { /* no‑op */ }

        @Override public void addInfo(String msg) { /* no‑op */ }

        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }

        @Override public void addWarn(String msg) { /* no‑op */ }

        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }

        @Override public void addError(String msg) { /* no‑op */ }

        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }

        // ----- LifeCycle -------------------------------------------------------
        @Override public void start() { started = true; }

        @Override public void stop() { started = false; }

        @Override public boolean isStarted() { return started; }
    }

    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
        // Ensure the system property is cleared before each test.
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    @After
    public void tearDown() {
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    @Test
    public void testInstallIfAsked_NoSystemProperty() {
        // No system property set → nothing should be added.
        StatusListenerConfigHelper.installIfAsked(context);
        assertTrue(((InMemoryStatusManager) context.getStatusManager()).listeners.isEmpty());
    }

    @Test
    public void testInstallIfAsked_WithSysoutKeyword() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.SYSOUT);
        StatusListenerConfigHelper.installIfAsked(context);

        List<StatusListener> added = ((InMemoryStatusManager) context.getStatusManager()).listeners;
        assertEquals(1, added.size());
        assertTrue(added.get(0) instanceof OnConsoleStatusListener);
    }

    @Test
    public void testInstallIfAsked_WithCustomListenerClass() {
        // Use the fully‑qualified name of the inner test class.
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                StatusListenerConfigHelperTest.TestListener.class.getName());

        StatusListenerConfigHelper.installIfAsked(context);

        List<StatusListener> added = ((InMemoryStatusManager) context.getStatusManager()).listeners;
        assertEquals(1, added.size());
        assertTrue(added.get(0) instanceof TestListener);

        TestListener listener = (TestListener) added.get(0);
        // The helper should have injected the context.
        assertSame(context, listener.getContext());
        // Because TestListener implements LifeCycle, it must have been started.
        assertTrue(listener.isStarted());
    }

    @Test
    public void testInstallIfAsked_WithInvalidClassName() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "non.existent.ClassName");
        // The method should swallow the exception and simply not add a listener.
        StatusListenerConfigHelper.installIfAsked(context);
        assertTrue(((InMemoryStatusManager) context.getStatusManager()).listeners.isEmpty());
    }

    @Test
    public void testAddOnConsoleListenerInstance() {
        OnConsoleStatusListener consoleListener = new OnConsoleStatusListener();

        // The listener implements LifeCycle, so after the call it must be started.
        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, consoleListener);

        List<StatusListener> added = ((InMemoryStatusManager) context.getStatusManager()).listeners;
        assertEquals(1, added.size());
        assertSame(consoleListener, added.get(0));

        // Verify that the listener received the context.
        assertSame(context, ((ContextAware) consoleListener).getContext());

        // Verify that the listener was started.
        assertTrue(((LifeCycle) consoleListener).isStarted());
    }

    @Test
    public void testAddOnConsoleListenerInstance_NullListener() {
        // The public method does not guard against null, so we expect a NullPointerException.
        try {
            StatusListenerConfigHelper.addOnConsoleListenerInstance(context, null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
