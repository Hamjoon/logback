package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class StatusListenerConfigHelper_installIfAsked_Test {

    private Context context;

    private StatusManager statusManager;

    /**
     * A minimal {@link StatusListener} implementation used to verify that
     * {@code installIfAsked} can instantiate and start a user‑provided class.
     */
    public static class DummyListener implements StatusListener, ch.qos.logback.core.spi.LifeCycle {

        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        // LifeCycle does not declare isStopped(); we keep it for completeness
        // but do not annotate with @Override to avoid compilation errors.
        public boolean isStopped() {
            return !started;
        }

        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
            // no‑op for the test
        }
    }

    /**
     * A class that exists on the classpath but does NOT implement {@link StatusListener}.
     * Used to verify that such classes are ignored.
     */
    public static class NonListener {
        // empty – purpose is only to have a loadable class name
    }

    /**
     * A class whose constructor deliberately throws an exception.
     * Used to test that {@code installIfAsked} swallows instantiation failures.
     */
    public static class ThrowingListener implements StatusListener, ch.qos.logback.core.spi.LifeCycle {

        public ThrowingListener() {
            throw new IllegalStateException("Intentional construction failure");
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        // LifeCycle does not declare isStopped(); we keep it without @Override.
        public boolean isStopped() {
            return true;
        }

        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh context for every test to avoid cross‑test contamination
        context = new ContextBase();
        statusManager = context.getStatusManager();
        // Ensure the system property is cleared before each test
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the system property so it does not affect other tests
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    @Test
    void installIfAskedAddsListenerWhenPropertyIsSet() {
        // GIVEN – a system property that points to a concrete StatusListener implementation
        String listenerClassName = OnConsoleStatusListener.class.getName();
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, listenerClassName);
        // WHEN – the helper method is invoked
        StatusListenerConfigHelper.installIfAsked(context);
        // THEN – a single listener of the requested type should be registered and started
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size(), "Exactly one listener should have been added");
        StatusListener added = listeners.get(0);
        assertTrue(added instanceof OnConsoleStatusListener, "The added listener should be an instance of OnConsoleStatusListener");
        // OnConsoleStatusListener implements LifeCycle, so we can check its started state
        OnConsoleStatusListener ocl = (OnConsoleStatusListener) added;
        assertTrue(ocl.isStarted(), "The listener should have been started by the helper");
    }

    @Test
    void installIfAskedDoesNothingWhenPropertyIsMissingOrEmpty() {
        // GIVEN – no system property (or an empty value)
        // No action needed; property is already cleared by @BeforeEach
        // WHEN
        StatusListenerConfigHelper.installIfAsked(context);
        // THEN – the status manager should contain no listeners
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertTrue(listeners.isEmpty(), "No listeners should be added when the property is absent");
    }

    @Test
    void installIfAskedIgnoresBlankPropertyValue() {
        // GIVEN – a property that is blank or contains only whitespace
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "   ");
        // WHEN
        StatusListenerConfigHelper.installIfAsked(context);
        // THEN – still no listeners should be added
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertTrue(listeners.isEmpty(), "Blank property values should be ignored");
    }

    @Test
    @DisplayName("installIfAsked adds a custom StatusListener implementation")
    void installIfAskedAddsCustomListener() {
        // GIVEN – a custom listener class that implements StatusListener & LifeCycle
        String listenerClassName = DummyListener.class.getName();
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, listenerClassName);
        // WHEN
        StatusListenerConfigHelper.installIfAsked(context);
        // THEN – the custom listener should be present and started
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size(), "One custom listener should have been added");
        StatusListener added = listeners.get(0);
        assertTrue(added instanceof DummyListener, "Added listener should be an instance of DummyListener");
        DummyListener dummy = (DummyListener) added;
        assertTrue(dummy.isStarted(), "Custom listener should be started");
    }

    @Test
    @DisplayName("installIfAsked does nothing when property is missing")
    void installIfAskedDoesNothingWhenPropertyIsMissing() {
        // GIVEN – no system property (cleared by @BeforeEach)
        // WHEN
        StatusListenerConfigHelper.installIfAsked(context);
        // THEN – the status manager should contain no listeners
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertTrue(listeners.isEmpty(), "No listeners should be added when the property is absent");
    }

    @Test
    @DisplayName("installIfAsked does nothing when property is empty")
    void installIfAskedDoesNothingWhenPropertyIsEmpty() {
        // GIVEN – an empty string property
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "");
        // WHEN
        StatusListenerConfigHelper.installIfAsked(context);
        // THEN – still no listeners
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertTrue(listeners.isEmpty(), "Empty property values should be ignored");
    }

    @Test
    @DisplayName("installIfAsked ignores class that does not implement StatusListener")
    void installIfAskedIgnoresNonStatusListenerClass() {
        // GIVEN – a class that exists but does not implement StatusListener
        String listenerClassName = NonListener.class.getName();
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, listenerClassName);
        // WHEN
        StatusListenerConfigHelper.installIfAsked(context);
        // THEN – no listener should be added and no exception should be thrown
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertTrue(listeners.isEmpty(), "Classes not implementing StatusListener must be ignored without adding a listener");
    }

    @Test
    @DisplayName("installIfAsked gracefully handles instantiation exception")
    void installIfAskedHandlesInstantiationExceptionGracefully() {
        // GIVEN – a class whose constructor throws an exception
        String listenerClassName = ThrowingListener.class.getName();
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, listenerClassName);
        // WHEN – the helper is invoked (exception should be caught internally)
        assertDoesNotThrow(() -> StatusListenerConfigHelper.installIfAsked(context), "installIfAsked must not propagate instantiation exceptions");
        // THEN – no listener should be registered
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertTrue(listeners.isEmpty(), "When instantiation fails, no listener should be added");
    }
}
