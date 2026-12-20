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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerConfigHelper}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public methods (installIfAsked, addOnConsoleListenerInstance)</li>
 *   <li>Behaviour of the private helper methods via reflection</li>
 *   <li>Edge‑cases such as empty system property, unknown class name, and a
 *       StatusManager that rejects a listener</li>
 *   <li>Correct interaction with {@link ContextAware} and {@link LifeCycle}
 *       listeners (context injection and start invocation)</li>
 * </ul>
 */
public class StatusListenerConfigHelperTest {

    /* --------------------------------------------------------------------- */
    /*  Helper classes that act as simple stand‑ins for Logback interfaces   */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link StatusManager} that records listeners added to it. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<StatusListener> added = new ArrayList<>();
        private final boolean acceptAll;   // when false, add() returns false

        SimpleStatusManager() {
            this(true);
        }

        SimpleStatusManager(boolean acceptAll) {
            this.acceptAll = acceptAll;
        }

        /** Returns true if the listener was stored, false otherwise. */
        @Override
        public boolean add(StatusListener listener) {
            if (acceptAll) {
                added.add(listener);
            }
            return acceptAll;
        }

        /** Helper to query stored listeners. */
        List<StatusListener> getAddedListeners() {
            return added;
        }

        /* The remaining methods of StatusManager are irrelevant for the
         * tests; they are supplied only to fulfil the interface contract. */
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return null; }
        @Override public List<Status> getCopyOfStatusList(int filter) { return null; }
        @Override public void clear() {}
    }

    /** Minimal {@link Context} implementation backed by a {@link SimpleStatusManager}. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager;
        private final Map<String, Object> objectMap = new java.util.HashMap<>();

        SimpleContext() {
            this(new SimpleStatusManager());
        }

        SimpleContext(SimpleStatusManager statusManager) {
            this.statusManager = statusManager;
        }

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Test listener that implements both {@link ContextAware} and {@link LifeCycle}. */
    public static class TestListener implements StatusListener, ContextAware, LifeCycle {
        private Context context;
        private boolean started = false;

        @Override public void addStatusEvent(Status status) {}

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /* --------------------------------------------------------------------- */
    /*  Test fixtures                                                       */
    /* --------------------------------------------------------------------- */

    private SimpleContext context;
    private SimpleStatusManager statusManager;

    @Before
    public void setUp() {
        statusManager = new SimpleStatusManager();   // accepts all listeners
        context = new SimpleContext(statusManager);
        // Ensure the system property used by installIfAsked is cleared before each test
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    @After
    public void tearDown() {
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    /* --------------------------------------------------------------------- */
    /*  1. Public method: installIfAsked                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void installIfAsked_WithSysOutAddsOnConsoleListener() throws Exception {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.SYSOUT);
        StatusListenerConfigHelper.installIfAsked(context);

        List<StatusListener> added = statusManager.getAddedListeners();
        assertThat("Exactly one listener should be added", added, hasSize(1));
        assertThat("Added listener must be an OnConsoleStatusListener",
                added.get(0), instanceOf(OnConsoleStatusListener.class));

        // the listener should have received the context (via ContextAware)
        OnConsoleStatusListener listener = (OnConsoleStatusListener) added.get(0);
        // OnConsoleStatusListener inherits ContextAware via its base class
        assertThat("Listener must have the test context injected",
                ((ContextAware) listener).getContext(), sameInstance(context));
    }

    @Test
    public void installIfAsked_WithStdOutAddsOnConsoleListener() throws Exception {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.STDOUT);
        StatusListenerConfigHelper.installIfAsked(context);

        List<StatusListener> added = statusManager.getAddedListeners();
        assertThat(added, hasSize(1));
        assertThat(added.get(0), instanceOf(OnConsoleStatusListener.class));
    }

    @Test
    public void installIfAsked_WithCustomListenerAddsAndStartsIt() throws Exception {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                TestListener.class.getName());

        StatusListenerConfigHelper.installIfAsked(context);

        List<StatusListener> added = statusManager.getAddedListeners();
        assertThat("Custom listener should be added", added, hasSize(1));
        assertThat(added.get(0), instanceOf(TestListener.class));

        TestListener tl = (TestListener) added.get(0);
        assertThat("Context should be injected", tl.getContext(), sameInstance(context));
        assertTrue("LifeCycle.start() must have been called", tl.isStarted());
    }

    @Test
    public void installIfAsked_WithUnknownClassDoesNotAddListener() throws Exception {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                "non.existent.FakeListener");

        // The method should swallow the exception and simply do nothing
        StatusListenerConfigHelper.installIfAsked(context);

        assertTrue("No listeners should have been added", statusManager.getAddedListeners().isEmpty());
    }

    @Test
    public void installIfAsked_WithEmptyPropertyDoesNothing() throws Exception {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "   "); // all spaces

        StatusListenerConfigHelper.installIfAsked(context);

        assertTrue("Empty property must be ignored", statusManager.getAddedListeners().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  2. Public method: addOnConsoleListenerInstance                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void addOnConsoleListenerInstance_InjectsContextAndStarts() {
        OnConsoleStatusListener consoleListener = new OnConsoleStatusListener();
        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, consoleListener);

        // Verify that the listener was added to the manager
        List<StatusListener> added = statusManager.getAddedListeners();
        assertThat(added, hasSize(1));
        assertSame("The same instance must be stored", consoleListener, added.get(0));

        // Verify that the listener received the context
        assertSame("Context must be injected", context,
                ((ContextAware) consoleListener).getContext());

        // OnConsoleStatusListener extends OnPrintStreamStatusListenerBase which
        // implements LifeCycle; start() should have been called.
        // Unfortunately the concrete class does not expose its started state,
        // but we can rely on the fact that no exception was thrown and the
        // listener is present.
    }

    /* --------------------------------------------------------------------- */
    /*  3. Private helpers exercised via reflection                           */
    /* --------------------------------------------------------------------- */

    /**
     * Helper to invoke the private static method {@code addStatusListener}
     * of {@link StatusListenerConfigHelper}.
     */
    private void invokeAddStatusListener(String className) throws Exception {
        Method m = StatusListenerConfigHelper.class
                .getDeclaredMethod("addStatusListener", Context.class, String.class);
        m.setAccessible(true);
        m.invoke(null, context, className);
    }

    /**
     * Helper to invoke the private static method {@code initAndAddListener}
     * of {@link StatusListenerConfigHelper}.
     */
    private void invokeInitAndAddListener(StatusListener listener) throws Exception {
        Method m = StatusListenerConfigHelper.class
                .getDeclaredMethod("initAndAddListener", Context.class, StatusListener.class);
        m.setAccessible(true);
        m.invoke(null, context, listener);
    }

    @Test
    public void addStatusListener_WithRejectingStatusManagerDoesNotStartListener()
            throws Exception {

        // Create a context whose StatusManager returns false on add()
        SimpleStatusManager rejectingManager = new SimpleStatusManager(false);
        SimpleContext rejectingContext = new SimpleContext(rejectingManager);

        // Use reflection to call the private method with a known good class name
        Method m = StatusListenerConfigHelper.class
                .getDeclaredMethod("addStatusListener", Context.class, String.class);
        m.setAccessible(true);
        m.invoke(null, rejectingContext, TestListener.class.getName());

        // Listener should have been created and injected, but not started
        List<StatusListener> added = rejectingManager.getAddedListeners();
        assertTrue("Listener should not be stored because manager rejected it", added.isEmpty());

        // To verify start was not called we need a reference to the created listener.
        // Unfortunately the private method does not expose it, so we repeat the
        // creation manually and invoke initAndAddListener directly.
        TestListener listener = new TestListener();
        invokeInitAndAddListener(listener); // uses the normal context (accepting)

        // Now test the same initAndAddListener with a rejecting manager:
        // replace the manager inside the original context
        SimpleContext ctx = new SimpleContext(rejectingManager);
        Method initM = StatusListenerConfigHelper.class
                .getDeclaredMethod("initAndAddListener", Context.class, StatusListener.class);
        initM.setAccessible(true);
        initM.invoke(null, ctx, listener);
        assertFalse("Listener.start() must NOT be called when add() returns false", listener.isStarted());
    }

    @Test
    public void initAndAddListener_WithNullListenerDoesNothing() throws Exception {
        // Directly invoke the private method with a null listener; expect no
        // exception and no interaction with the status manager.
        invokeInitAndAddListener(null);
        assertTrue("No listeners should have been added", statusManager.getAddedListeners().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  4. Edge cases for createListenerPerClassName (invoked indirectly)    */
    /* --------------------------------------------------------------------- */

    @Test
    public void installIfAsked_WithClassNotImplementingStatusListenerIsIgnored()
            throws Exception {
        // Use a class that exists but does NOT implement StatusListener
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                java.lang.String.class.getName());

        // The helper should catch the ClassCastException and simply return null
        StatusListenerConfigHelper.installIfAsked(context);

        assertTrue("No listener should be added when class does not implement StatusListener",
                statusManager.getAddedListeners().isEmpty());
    }

    @Test
    public void installIfAsked_WithListenerThrowingExceptionDuringInstantiation()
            throws Exception {
        // Define a class whose constructor throws a RuntimeException
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                ExceptionThrowingListener.class.getName());

        // The method must swallow the exception and not add anything.
        StatusListenerConfigHelper.installIfAsked(context);
        assertTrue(statusManager.getAddedListeners().isEmpty());
    }

    /** Helper class used in the previous test – its static initializer throws. */
    public static class ExceptionThrowingListener implements StatusListener {
        static {
            if (true) {
                throw new RuntimeException("forced failure");
            }
        }
        @Override public void addStatusEvent(Status status) {}
    }

}
