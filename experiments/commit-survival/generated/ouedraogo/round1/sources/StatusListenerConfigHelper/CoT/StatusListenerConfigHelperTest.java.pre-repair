package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StatusListenerConfigHelperTest {

    /** -----------------------------------------------------------------
     *  Simple stub implementations needed for the tests.
     *  -----------------------------------------------------------------
     */

    /** Minimal {@link StatusManager} that records added listeners. */
    static class SimpleStatusManager implements StatusManager {
        final List<StatusListener> addedListeners = new ArrayList<>();

        @Override
        public boolean add(StatusListener listener) {
            addedListeners.add(listener);
            // always report that the listener was effectively added
            return true;
        }

        // The remaining methods of StatusManager are not used by the tests.
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void clear() {}
        @Override public void reset() {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Minimal {@link Context} implementation that returns the stub StatusManager
     *  and provides no‑op implementations for the remaining API. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent event) { /* no‑op */ }
    }

    /** A test listener that records whether {@link LifeCycle#start()} was invoked
     *  and whether the context was injected. */
    public static class TestListener implements StatusListener, LifeCycle, ContextAware {
        boolean started = false;
        Context injectedContext = null;

        // ----- LifeCycle -------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop() { /* no‑op */ }
        @Override public boolean isStarted() { return started; }

        // ----- StatusListener --------------------------------------------
        @Override public void addStatusEvent(Status status) { /* no‑op */ }

        // ----- ContextAware -----------------------------------------------
        @Override public void setContext(Context context) { this.injectedContext = context; }
        @Override public Context getContext() { return injectedContext; }
        @Override public void addStatus(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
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

    /** -----------------------------------------------------------------
     *  Public method signatures extracted from StatusListenerConfigHelper
     *  -----------------------------------------------------------------
     *
     *  public static void installIfAsked(Context context)
     *  static public void addOnConsoleListenerInstance(Context context,
     *                                                   OnConsoleStatusListener onConsoleStatusListener)
     *
     *  (The remaining helpers are private.)
     */

    /** ---------------------------------------------------------------
     *  1. Basic functionality – installIfAsked with SYSOUT
     *  --------------------------------------------------------------- */
    @Test
    public void installIfAskedAddsOnConsoleWhenSysoutIsSpecified() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.SYSOUT);

        StatusListenerConfigHelper.installIfAsked(context);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertThat(sm.addedListeners, hasSize(1));
        assertThat(sm.addedListeners.get(0), instanceOf(OnConsoleStatusListener.class));

        // OnConsoleStatusListener implements ContextAware – verify context injection
        OnConsoleStatusListener listener = (OnConsoleStatusListener) sm.addedListeners.get(0);
        assertThat(((ContextAware) listener).getContext(), is(context));
    }

    /** ---------------------------------------------------------------
     *  2. Basic functionality – installIfAsked with STDOUT (case‑insensitive)
     *  --------------------------------------------------------------- */
    @Test
    public void installIfAskedAddsOnConsoleWhenStdoutIsSpecified_IgnoringCase() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "stdout"); // lower‑case on purpose

        StatusListenerConfigHelper.installIfAsked(context);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertThat(sm.addedListeners, hasSize(1));
        assertThat(sm.addedListeners.get(0), instanceOf(OnConsoleStatusListener.class));
    }

    /** ---------------------------------------------------------------
     *  3. Custom listener – class name points to a user‑defined listener.
     *     Verify that the listener is instantiated, added, receives the
     *     context and its start() method is called.
     *  --------------------------------------------------------------- */
    @Test
    public void installIfAskedInstantiatesCustomListenerAndStartsIt() {
        // Fully qualified name of the test listener defined above
        String fqcn = this.getClass().getName() + "$TestListener";
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, fqcn);

        StatusListenerConfigHelper.installIfAsked(context);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertThat("Exactly one listener should have been added", sm.addedListeners, hasSize(1));

        StatusListener added = sm.addedListeners.get(0);
        assertThat("Added listener must be an instance of TestListener", added, instanceOf(TestListener.class));

        TestListener testListener = (TestListener) added;
        assertTrue("Listener.start() should have been invoked", testListener.started);
        assertThat("Listener should have received the context", testListener.getContext(), is(context));
    }

    /** ---------------------------------------------------------------
     *  4. Edge case – system property points to a non‑existent class.
     *     The helper should swallow the reflection exception and **not**
     *     add any listener.
     *  --------------------------------------------------------------- */
    @Test
    public void installIfAskedWithInvalidClassDoesNotAddListener() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "non.existent.FakeListener");

        StatusListenerConfigHelper.installIfAsked(context);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertThat("No listeners should be added when class cannot be instantiated", sm.addedListeners, hasSize(0));
    }

    /** ---------------------------------------------------------------
     *  5. Edge case – system property is not set (null/empty).  No action
     *     should be taken.
     *  --------------------------------------------------------------- */
    @Test
    public void installIfAskedWhenPropertyIsMissingDoesNothing() {
        // Property is already cleared in setUp()
        StatusListenerConfigHelper.installIfAsked(context);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertThat(sm.addedListeners, hasSize(0));
    }

    /** ---------------------------------------------------------------
     *  6. addOnConsoleListenerInstance – verifies that the supplied
     *     OnConsoleStatusListener gets its context set, is added to the
     *     StatusManager and is started.
     *  --------------------------------------------------------------- */
    @Test
    public void addOnConsoleListenerInstanceAddsListenerAndStartsIt() {
        OnConsoleStatusListener consoleListener = new OnConsoleStatusListener();

        // The listener implements ContextAware and LifeCycle (through its superclass)
        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, consoleListener);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertThat(sm.addedListeners, hasSize(1));
        assertThat(sm.addedListeners.get(0), sameInstance((StatusListener) consoleListener));

        // Verify that the context was injected
        assertThat(((ContextAware) consoleListener).getContext(), is(context));

        // Verify that the listener was started – OnPrintStreamStatusListenerBase
        // implements LifeCycle; we can check the internal started flag via reflection
        // because the field is protected.  A simpler approach is to ensure that the
        // listener is an instance of LifeCycle and that isStarted() returns true.
        assertTrue("OnConsoleStatusListener should be started", ((LifeCycle) consoleListener).isStarted());
    }
}
