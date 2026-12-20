package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusListenerConfigHelperTest {

    private static final String STATUS_LISTENER_CLASS_KEY = CoreConstants.STATUS_LISTENER_CLASS_KEY;

    private TestContext testContext;
    private TestStatusManager testStatusManager;

    @Before
    public void setUp() {
        testStatusManager = new TestStatusManager();
        testContext = new TestContext(testStatusManager);
    }

    @After
    public void tearDown() {
        System.clearProperty(STATUS_LISTENER_CLASS_KEY);
    }

    /**
     * Verify that {@code installIfAsked} reacts to the system property
     * {@code CoreConstants.STATUS_LISTENER_CLASS_KEY} set to {@code "SYSOUT"} (or {@code "STDOUT"})
     * by installing an {@link OnConsoleStatusListener}.
     */
    @Test
    public void installIfAsked_withSysoutInstallsOnConsoleListener() {
        System.setProperty(STATUS_LISTENER_CLASS_KEY, CoreConstants.SYSOUT);

        StatusListenerConfigHelper.installIfAsked(testContext);

        // exactly one listener must have been added
        assertThat(testStatusManager.addedListeners, hasSize(1));
        StatusListener added = testStatusManager.addedListeners.get(0);
        assertTrue(added instanceof OnConsoleStatusListener);

        // the listener must have received the context
        OnConsoleStatusListener consoleListener = (OnConsoleStatusListener) added;
        assertSame(testContext, ((ContextAware) consoleListener).getContext());

        // as the listener implements LifeCycle, it must have been started
        assertTrue(((LifeCycle) consoleListener).isStarted());
    }

    /**
     * Verify that a fully‑qualified custom listener class name supplied via the
     * system property is instantiated, added, receives the context and is started.
     */
    @Test
    public void installIfAsked_withCustomListenerClassInstallsThatListener() {
        System.setProperty(STATUS_LISTENER_CLASS_KEY, MyStatusListener.class.getName());

        StatusListenerConfigHelper.installIfAsked(testContext);

        assertThat(testStatusManager.addedListeners, hasSize(1));
        StatusListener added = testStatusManager.addedListeners.get(0);
        assertTrue(added instanceof MyStatusListener);

        MyStatusListener listener = (MyStatusListener) added;
        // context must be set
        assertSame(testContext, listener.context);
        // LifeCycle start must have been invoked
        assertTrue(listener.started);
    }

    /**
     * Verify that an invalid class name does not cause an exception and no listener is added.
     */
    @Test
    public void installIfAsked_withInvalidClassNameDoesNotAddListener() {
        System.setProperty(STATUS_LISTENER_CLASS_KEY, "non.existing.ClassName");

        // should not throw
        StatusListenerConfigHelper.installIfAsked(testContext);

        // no listener added
        assertTrue(testStatusManager.addedListeners.isEmpty());
    }

    /**
     * Directly test the private {@code createListenerPerClassName} method via reflection.
     * Confirm that a valid class name returns a listener and an invalid one returns {@code null}.
     */
    @Test
    public void createListenerPerClassName_reflection() throws Exception {
        java.lang.reflect.Method m = StatusListenerConfigHelper.class
                .getDeclaredMethod("createListenerPerClassName", Context.class, String.class);
        m.setAccessible(true);

        // valid class
        Object result = m.invoke(null, testContext, OnErrorConsoleStatusListener.class.getName());
        assertNotNull(result);
        assertTrue(result instanceof OnErrorConsoleStatusListener);

        // invalid class
        Object resultInvalid = m.invoke(null, testContext, "does.not.Exist");
        assertNull(resultInvalid);
    }

    /**
     * Verify that {@code addOnConsoleListenerInstance} adds the supplied listener,
     * sets its context and starts it.
     */
    @Test
    public void addOnConsoleListenerInstance_addsAndStartsListener() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        StatusListenerConfigHelper.addOnConsoleListenerInstance(testContext, listener);

        assertThat(testStatusManager.addedListeners, contains((StatusListener) listener));
        assertSame(testContext, ((ContextAware) listener).getContext());
        assertTrue(((LifeCycle) listener).isStarted());
    }

    /**
     * When the {@link StatusManager#add(StatusListener)} method returns {@code false},
     * the listener must not be started even if it implements {@link LifeCycle}.
     */
    @Test
    public void initAndAddListener_whenStatusManagerRejectsListenerDoesNotStart() throws Exception {
        // custom status manager that rejects addition
        TestStatusManager rejectingManager = new TestStatusManager(false);
        TestContext rejectingContext = new TestContext(rejectingManager);

        MyStatusListener listener = new MyStatusListener();

        // invoke private initAndAddListener via reflection
        java.lang.reflect.Method m = StatusListenerConfigHelper.class
                .getDeclaredMethod("initAndAddListener", Context.class, StatusListener.class);
        m.setAccessible(true);
        m.invoke(null, rejectingContext, listener);

        // listener was added (the manager records it) but not started
        assertThat(rejectingManager.addedListeners, contains((StatusListener) listener));
        assertFalse(listener.started);
    }

    // -------------------------------------------------------------------------
    // Helper classes used in the tests
    // -------------------------------------------------------------------------

    /**
     * Minimal {@link Context} implementation used for testing.
     */
    private static class TestContext implements Context {

        private final TestStatusManager statusManager;
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        TestContext(TestStatusManager statusManager) {
            this.statusManager = statusManager;
        }

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
        }

        @Override
        public String getName() {
            return "test-context";
        }

        @Override
        public void setName(String name) {
            // no‑op for test
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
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
        public void register(LifeCycle component) {
            // no‑op for test
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op for test
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op for test
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op for test
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent event) {
            // no‑op for test
        }
    }

    /**
     * Minimal {@link StatusManager} implementation that records added listeners.
     */
    private static class TestStatusManager implements StatusManager {

        private final List<StatusListener> listeners = new ArrayList<>();
        private final boolean returnValueOnAdd;

        /**
         * @param returnValueOnAdd the value that {@link #add(StatusListener)} should return.
         */
        TestStatusManager() {
            this(true);
        }

        TestStatusManager(boolean returnValueOnAdd) {
            this.returnValueOnAdd = returnValueOnAdd;
        }

        @Override
        public boolean add(StatusListener listener) {
            listeners.add(listener);
            return returnValueOnAdd;
        }

        // expose the added listeners for assertions
        List<StatusListener> getAddedListeners() {
            return listeners;
        }

        // The original test class accesses this field directly
        List<StatusListener> addedListeners = listeners;

        // -----------------------------------------------------------------
        // The rest of the StatusManager contract is not needed for these tests.
        // Stub them with empty implementations.
        // -----------------------------------------------------------------
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public List<StatusListener> getCopyOfListenerList() { return Collections.emptyList(); }
        @Override public void clear() {}
    }

    /**
     * A simple {@link StatusListener} that also implements {@link ContextAware}
     * and {@link LifeCycle} so we can verify that the helper correctly sets the
     * context and starts the listener.
     */
    public static class MyStatusListener implements StatusListener, ContextAware, LifeCycle {

        Context context;
        boolean started = false;
        boolean stopped = false;

        // ----- StatusListener -------------------------------------------------
        @Override
        public void addStatusEvent(Status status) {
            // no‑op for test
        }

        // ----- ContextAware ---------------------------------------------------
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

        // ----- LifeCycle -------------------------------------------------------
        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            stopped = true;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }
}
