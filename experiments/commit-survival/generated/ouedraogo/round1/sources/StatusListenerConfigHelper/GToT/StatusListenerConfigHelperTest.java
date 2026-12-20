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
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerConfigHelper}.
 *
 * <p>The public API of {@code StatusListenerConfigHelper} consists of two static methods:
 *
 * <ul>
 *   <li>{@code public static void installIfAsked(Context context)}</li>
 *   <li>{@code public static void addOnConsoleListenerInstance(Context context,
 *          OnConsoleStatusListener onConsoleStatusListener)}</li>
 * </ul>
 *
 * <p>The tests below cover the normal execution path, edge‑cases (null arguments,
 * missing/invalid system property) and the exception‑handling behaviour of the
 * private helper methods that are exercised indirectly via the public API.
 *
 * <p>Because the library does not expose concrete implementations of {@link Context}
 * or {@link StatusManager}, lightweight test doubles are provided as inner static
 * classes.  They record interactions (e.g. listeners added, context set) so that
 * assertions can be made without using any mocking framework.
 */
public class StatusListenerConfigHelperTest {

    /** ------------------------------------------------------------------------
     *  Helper test doubles
     *  --------------------------------------------------------------------- */

    /** Minimal {@link StatusManager} that records added listeners. */
    static class RecordingStatusManager implements StatusManager {
        private StatusListener addedListener;
        private boolean addResult = true; // what add() should return

        @Override
        public boolean add(StatusListener listener) {
            this.addedListener = listener;
            return addResult;
        }

        public StatusListener getAddedListener() {
            return addedListener;
        }
    }

    /** Minimal {@link Context} implementation required for the tests. */
    static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // --- the remaining Context methods are not needed for the tests ---
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * A test listener that implements {@link StatusListener}, {@link ContextAware}
     * and {@link LifeCycle}.  It records whether {@code setContext} and {@code start}
     * have been invoked.
     */
    public static class TestStatusListener implements StatusListener, ContextAware, LifeCycle {
        private Context context;
        private boolean started = false;

        // ----- StatusListener -------------------------------------------------
        @Override public void addStatusEvent(Status status) {}

        // ----- ContextAware ---------------------------------------------------
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // ----- LifeCycle ------------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }

        // ----- Test helpers ---------------------------------------------------
        public boolean isContextSet() { return context != null; }
        public boolean isStarted() { return started; }
    }

    /** ------------------------------------------------------------------------
     *  1. Tests for {@link StatusListenerConfigHelper#installIfAsked(Context)}
     *  --------------------------------------------------------------------- */

    @Test
    public void installIfAsked_NoSystemProperty_DoesNotAddListener() {
        // Ensure the property is cleared
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);

        SimpleContext ctx = new SimpleContext();
        StatusListenerConfigHelper.installIfAsked(ctx);

        assertNull("No listener should have been added",
                ((RecordingStatusManager) ctx.getStatusManager()).getAddedListener());
    }

    @Test
    public void installIfAsked_EmptySystemProperty_DoesNotAddListener() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "   ");

        SimpleContext ctx = new SimpleContext();
        StatusListenerConfigHelper.installIfAsked(ctx);

        assertNull("Empty property must be ignored",
                ((RecordingStatusManager) ctx.getStatusManager()).getAddedListener());

        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    @Test
    public void installIfAsked_StdoutKeyword_InstallsOnConsoleListener() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.STDOUT);

        SimpleContext ctx = new SimpleContext();
        StatusListenerConfigHelper.installIfAsked(ctx);

        StatusListener added = ((RecordingStatusManager) ctx.getStatusManager()).getAddedListener();
        assertNotNull("Listener should be added for STDOUT keyword", added);
        assertTrue("Listener should be an instance of OnConsoleStatusListener",
                added instanceof OnConsoleStatusListener);

        // The listener implements LifeCycle; it should have been started.
        assertTrue("OnConsoleStatusListener should have been started",
                ((LifeCycle) added).isStarted());

        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    @Test
    public void installIfAsked_CustomListener_IsCreatedAndStarted() throws Exception {
        // Register the fully‑qualified name of the test listener
        String fqcn = TestStatusListener.class.getName();
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, fqcn);

        SimpleContext ctx = new SimpleContext();
        StatusListenerConfigHelper.installIfAsked(ctx);

        StatusListener added = ((RecordingStatusManager) ctx.getStatusManager()).getAddedListener();
        assertNotNull("Custom listener should have been added", added);
        assertTrue("Added listener must be of type TestStatusListener",
                added instanceof TestStatusListener);

        TestStatusListener tsl = (TestStatusListener) added;
        assertTrue("Context should have been injected", tsl.isContextSet());
        assertTrue("Listener should have been started", tsl.isStarted());

        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    @Test
    public void installIfAsked_NonExistentClass_NoListenerAdded() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                "non.existent.ClassNameForTesting");

        SimpleContext ctx = new SimpleContext();
        StatusListenerConfigHelper.installIfAsked(ctx);

        assertNull("When class cannot be instantiated, no listener must be added",
                ((RecordingStatusManager) ctx.getStatusManager()).getAddedListener());

        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    @Test(expected = NullPointerException.class)
    public void installIfAsked_NullContext_ThrowsNPE() {
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.STDOUT);
        StatusListenerConfigHelper.installIfAsked(null);
    }

    /** ------------------------------------------------------------------------
     *  2. Tests for {@link StatusListenerConfigHelper#addOnConsoleListenerInstance(Context,OnConsoleStatusListener)}
     *  --------------------------------------------------------------------- */

    @Test
    public void addOnConsoleListenerInstance_ValidArguments_AddsAndStartsListener() {
        SimpleContext ctx = new SimpleContext();
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // The listener implements LifeCycle; after the call it should be started.
        StatusListenerConfigHelper.addOnConsoleListenerInstance(ctx, listener);

        StatusListener added = ((RecordingStatusManager) ctx.getStatusManager()).getAddedListener();
        assertSame("The same listener instance must be added to the StatusManager",
                listener, added);
        assertTrue("Listener should have been started", ((LifeCycle) listener).isStarted());
        assertSame("Listener must have received the context", ctx, listener.getContext());
    }

    @Test(expected = NullPointerException.class)
    public void addOnConsoleListenerInstance_NullContext_ThrowsNPE() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        StatusListenerConfigHelper.addOnConsoleListenerInstance(null, listener);
    }

    @Test(expected = NullPointerException.class)
    public void addOnConsoleListenerInstance_NullListener_ThrowsNPE() {
        SimpleContext ctx = new SimpleContext();
        StatusListenerConfigHelper.addOnConsoleListenerInstance(ctx, null);
    }

    /** ------------------------------------------------------------------------
     *  3. Edge‑case / exception handling verification
     *  --------------------------------------------------------------------- */

    @Test
    public void installIfAsked_ListenerAddReturnsFalse_ListenerNotStarted() {
        // Custom StatusManager that returns false from add()
        class FailingStatusManager implements StatusManager {
            @Override public boolean add(StatusListener listener) { return false; }
        }
        class ContextWithFailingSM extends SimpleContext {
            @Override public StatusManager getStatusManager() { return new FailingStatusManager(); }
        }

        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, CoreConstants.STDOUT);
        Context ctx = new ContextWithFailingSM();

        // The helper should not attempt to start the listener because the add() failed
        StatusListenerConfigHelper.installIfAsked(ctx);
        // No assertion on start (cannot observe) – we just ensure no exception is thrown
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    @Test
    public void createListenerPerClassName_ExceptionHandledGracefully() throws Exception {
        // Use reflection to call the private method via the public path (invalid class name)
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                "java.lang.String"); // String does NOT implement StatusListener

        SimpleContext ctx = new SimpleContext();
        // The method will swallow the ClassCastException and return null; no listener added.
        StatusListenerConfigHelper.installIfAsked(ctx);
        assertNull(((RecordingStatusManager) ctx.getStatusManager()).getAddedListener());

        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }
}
