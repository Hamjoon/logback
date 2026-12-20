package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class StatusListenerConfigHelperTest {

    /** Simple {@link StatusManager} that records listeners added to it. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<StatusListener> addedListeners = new ArrayList<>();

        @Override
        public boolean add(StatusListener listener) {
            addedListeners.add(listener);
            return true; // always report successful addition
        }

        // The remaining methods are not needed for the tests – they can stay no‑ops.
        @Override public void add(Status status) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int maxSize) { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int maxSize, boolean includeFixable) { return Collections.emptyList(); }
        @Override public void remove(Status status) {}
        @Override public void clear() {}
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) {}
        @Override public void reset() {}
        @Override public void reset(long timestamp) {}

        public List<StatusListener> getAddedListeners() {
            return addedListeners;
        }
    }

    /** Minimal {@link Context} implementation that only supplies a {@link RecordingStatusManager}. */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // The remaining methods are irrelevant for the current test suite.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** A tiny custom {@link StatusListener} used to verify reflective instantiation. */
    public static class MyTestListener implements StatusListener, LifeCycle, ContextAware {
        private boolean started = false;
        private Context context;

        @Override public void addStatusEvent(Status status) {}

        // LifeCycle ------------------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }

        // ContextAware ---------------------------------------------------------
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
        // Ensure the property is cleared before each test
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    @After
    public void tearDown() {
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    /** --------------------------------------------------------------
     *  Test installIfAsked when no system property is defined.
     *  Expected: nothing is added to the StatusManager.
     *  ------------------------------------------------------------*/
    @Test
    public void installIfAsked_NoProperty_NoListenerAdded() {
        // pre‑condition: no property set
        assertNull(System.getProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY));

        StatusListenerConfigHelper.installIfAsked(context);

        RecordingStatusManager sm = (RecordingStatusManager) context.getStatusManager();
        assertTrue("No listeners should have been added", sm.getAddedListeners().isEmpty());
    }

    /** --------------------------------------------------------------
     *  Test installIfAsked with the special value "stdout".
     *  Expected: an {@link OnConsoleStatusListener} is added and started.
     *  ------------------------------------------------------------*/
    @Test
    public void installIfAsked_Stdout_InstallsOnConsoleListener() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.STDOUT);

        StatusListenerConfigHelper.installIfAsked(context);

        RecordingStatusManager sm = (RecordingStatusManager) context.getStatusManager();
        List<StatusListener> listeners = sm.getAddedListeners();

        assertEquals("Exactly one listener should be added", 1, listeners.size());
        StatusListener listener = listeners.get(0);
        assertTrue("Listener must be an OnConsoleStatusListener", listener instanceof OnConsoleStatusListener);
        assertTrue("Listener should have been started", ((LifeCycle) listener).isStarted());
    }

    /** --------------------------------------------------------------
     *  Test installIfAsked with a fully‑qualified custom listener class.
     *  Expected: the class is instantiated via reflection, added and started.
     *  ------------------------------------------------------------*/
    @Test
    public void installIfAsked_CustomClass_InstantiatesAndStartsListener() {
        String fqcn = MyTestListener.class.getName();
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, fqcn);

        StatusListenerConfigHelper.installIfAsked(context);

        RecordingStatusManager sm = (RecordingStatusManager) context.getStatusManager();
        List<StatusListener> listeners = sm.getAddedListeners();

        assertEquals("Exactly one listener should be added", 1, listeners.size());
        assertTrue("Listener must be an instance of MyTestListener", listeners.get(0) instanceof MyTestListener);
        MyTestListener myListener = (MyTestListener) listeners.get(0);
        assertTrue("Custom listener should have been started", myListener.isStarted());
        assertSame("Context should have been injected", context, myListener.getContext());
    }

    /** --------------------------------------------------------------
     *  Test installIfAsked with a non‑existent class name.
     *  Expected: no listener is added and no exception propagates.
     *  ------------------------------------------------------------*/
    @Test
    public void installIfAsked_NonExistentClass_NoListenerAdded() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "com.example.DoesNotExist");

        // The method should swallow the reflection exception and simply do nothing.
        StatusListenerConfigHelper.installIfAsked(context);

        RecordingStatusManager sm = (RecordingStatusManager) context.getStatusManager();
        assertTrue("No listeners should have been added for a bad class name", sm.getAddedListeners().isEmpty());
    }

    /** --------------------------------------------------------------
     *  Test the public helper addOnConsoleListenerInstance.
     *  Expected: the supplied listener is added to the manager and started.
     *  ------------------------------------------------------------*/
    @Test
    public void addOnConsoleListenerInstance_AddsAndStartsListener() {
        OnConsoleStatusListener onConsole = new OnConsoleStatusListener();

        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, onConsole);

        RecordingStatusManager sm = (RecordingStatusManager) context.getStatusManager();
        List<StatusListener> listeners = sm.getAddedListeners();

        assertEquals("Exactly one listener should be added", 1, listeners.size());
        assertSame("The same instance should be stored", onConsole, listeners.get(0));
        assertTrue("Listener should be started", ((LifeCycle) onConsole).isStarted());
        assertSame("Context should be set on the listener", context, ((ContextAware) onConsole).getContext());
    }
}
