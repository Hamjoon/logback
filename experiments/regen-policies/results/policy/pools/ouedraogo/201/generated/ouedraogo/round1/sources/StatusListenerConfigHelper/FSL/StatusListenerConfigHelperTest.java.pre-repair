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
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class StatusListenerConfigHelperTest {

    private static final String PROP_KEY = CoreConstants.STATUS_LISTENER_CLASS_KEY;
    private String originalProp;

    @Before
    public void saveOriginalProperty() {
        originalProp = System.getProperty(PROP_KEY);
    }

    @After
    public void restoreOriginalProperty() {
        if (originalProp != null) {
            System.setProperty(PROP_KEY, originalProp);
        } else {
            System.clearProperty(PROP_KEY);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper test implementations
     * --------------------------------------------------------------------- */

    /** Minimal {@link StatusManager} implementation that records listeners. */
    static class RecordingStatusManager implements StatusManager {
        final List<StatusListener> added = new ArrayList<>();
        final boolean addResult;

        RecordingStatusManager() {
            this(true);
        }

        RecordingStatusManager(boolean addResult) {
            this.addResult = addResult;
        }

        @Override
        public boolean add(StatusListener listener) {
            added.add(listener);
            return addResult;
        }

        // The remaining methods of StatusManager are not needed for these tests.
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void add(StatusListener listener, boolean reset) {}
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() {}
    }

    /** Minimal {@link Context} implementation used by the tests. */
    static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager;
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        SimpleContext() {
            this(new RecordingStatusManager());
        }

        SimpleContext(RecordingStatusManager statusManager) {
            this.statusManager = statusManager;
        }

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
    }

    /** A simple listener that records whether it has been started and which context was set. */
    public static class SimpleListener implements StatusListener, LifeCycle, ContextAware {
        private boolean started = false;
        private Context context = null;

        @Override public void addStatusEvent(Status status) {}

        // LifeCycle
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }

        // ContextAware
        @Override public void setContext(Context ctx) { this.context = ctx; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /* --------------------------------------------------------------------- *
     *  Tests for installIfAsked (which exercises addStatusListener)
     * --------------------------------------------------------------------- */

    @Test
    public void installIfAskedWithSysoutAddsOnConsoleListener() {
        System.setProperty(PROP_KEY, CoreConstants.SYSOUT);
        SimpleContext ctx = new SimpleContext();

        StatusListenerConfigHelper.installIfAsked(ctx);

        // The RecordingStatusManager should contain exactly one listener of the expected type.
        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        assertTrue(sm.added.get(0) instanceof OnConsoleStatusListener);

        // The listener must have received the context and been started.
        OnConsoleStatusListener listener = (OnConsoleStatusListener) sm.added.get(0);
        assertSame(ctx, ((ContextAware) listener).getContext());
        assertTrue(((LifeCycle) listener).isStarted());
    }

    @Test
    public void installIfAskedWithCustomListenerAddsAndStartsIt() {
        System.setProperty(PROP_KEY, SimpleListener.class.getName());
        SimpleContext ctx = new SimpleContext();

        StatusListenerConfigHelper.installIfAsked(ctx);

        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        assertTrue(sm.added.get(0) instanceof SimpleListener);

        SimpleListener listener = (SimpleListener) sm.added.get(0);
        assertSame(ctx, listener.getContext());
        assertTrue(listener.isStarted());
    }

    @Test
    public void installIfAskedWithInvalidClassDoesNotThrow() {
        System.setProperty(PROP_KEY, "non.existing.ClassName");
        SimpleContext ctx = new SimpleContext();

        // Should swallow the exception and simply not add a listener.
        StatusListenerConfigHelper.installIfAsked(ctx);

        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertTrue(sm.added.isEmpty());
    }

    @Test
    public void installIfAskedWhenPropertyIsMissingDoesNothing() {
        System.clearProperty(PROP_KEY);
        SimpleContext ctx = new SimpleContext();

        StatusListenerConfigHelper.installIfAsked(ctx);

        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertTrue(sm.added.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  Direct tests for addOnConsoleListenerInstance
     * --------------------------------------------------------------------- */

    @Test
    public void addOnConsoleListenerInstanceAddsAndStartsListener() {
        SimpleContext ctx = new SimpleContext();
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        StatusListenerConfigHelper.addOnConsoleListenerInstance(ctx, listener);

        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        assertSame(listener, sm.added.get(0));

        // Verify that the listener received the context and was started.
        assertSame(ctx, ((ContextAware) listener).getContext());
        assertTrue(((LifeCycle) listener).isStarted());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the private createListenerPerClassName (via reflection)
     * --------------------------------------------------------------------- */

    @Test
    public void createListenerPerClassNameCreatesInstance() throws Exception {
        // Use reflection to call the private method.
        java.lang.reflect.Method m = StatusListenerConfigHelper.class
                .getDeclaredMethod("createListenerPerClassName", Context.class, String.class);
        m.setAccessible(true);

        SimpleContext ctx = new SimpleContext();
        Object result = m.invoke(null, ctx, SimpleListener.class.getName());

        assertNotNull(result);
        assertTrue(result instanceof SimpleListener);
    }

    @Test
    public void createListenerPerClassNameReturnsNullOnFailure() throws Exception {
        java.lang.reflect.Method m = StatusListenerConfigHelper.class
                .getDeclaredMethod("createListenerPerClassName", Context.class, String.class);
        m.setAccessible(true);

        SimpleContext ctx = new SimpleContext();
        Object result = m.invoke(null, ctx, "non.existing.Class");

        assertNull(result);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for initAndAddListener behavior when add() returns false
     * --------------------------------------------------------------------- */

    @Test
    public void initAndAddListenerDoesNotStartWhenAddFails() throws Exception {
        // Create a StatusManager that returns false from add().
        RecordingStatusManager failingManager = new RecordingStatusManager(false);
        SimpleContext ctx = new SimpleContext(failingManager);
        SimpleListener listener = new SimpleListener();

        // Invoke the private initAndAddListener via reflection.
        java.lang.reflect.Method m = StatusListenerConfigHelper.class
                .getDeclaredMethod("initAndAddListener", Context.class, StatusListener.class);
        m.setAccessible(true);
        m.invoke(null, ctx, listener);

        // Listener should have its context set but must not be started because add() failed.
        assertSame(ctx, listener.getContext());
        assertFalse(listener.isStarted());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for addStatusListener handling of the "stdout" alias
     * --------------------------------------------------------------------- */

    @Test
    public void addStatusListenerAcceptsStdoutAlias() throws Exception {
        // Directly invoke the private addStatusListener using reflection.
        java.lang.reflect.Method m = StatusListenerConfigHelper.class
                .getDeclaredMethod("addStatusListener", Context.class, String.class);
        m.setAccessible(true);

        SimpleContext ctx = new SimpleContext();
        m.invoke(null, ctx, CoreConstants.STDOUT);

        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        assertTrue(sm.added.get(0) instanceof OnConsoleStatusListener);
    }

    /* --------------------------------------------------------------------- *
     *  Helper to clear system property after each test (already in @After)
     * --------------------------------------------------------------------- */
}
