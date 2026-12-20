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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.security.Permission;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusListenerConfigHelper_installIfAsked_Test {

    private Context context;

    private StatusManager statusManager;

    private static final String PROP_KEY = CoreConstants.STATUS_LISTENER_CLASS_KEY;

    /* --------------------------------------------------------------
     *  Helper listener implementations used by several test cases.
     * -------------------------------------------------------------- */
    public static class NoArgListener implements StatusListener {

        private boolean started = false;

//         @Override
//         public void start() {
//             started = true;
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return started;
//         }

        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
        }

//         @Override
//         public void setContext(Context context) {
//         }
    }

    /**
     * Abstract listener – cannot be instantiated.
     */
    public static abstract class AbstractListener implements StatusListener {

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
        }

//         @Override
//         public void setContext(Context context) {
//         }
    }

    /**
     * Listener without a public no‑arg constructor.
     */
    public static class ListenerWithoutNoArg implements StatusListener {

        public ListenerWithoutNoArg(String dummy) {
        }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
        }

//         @Override
//         public void setContext(Context context) {
//         }
    }

    /**
     * Listener with a private no‑arg constructor – illegal access.
     */
    public static class PrivateCtorListener implements StatusListener {

        private PrivateCtorListener() {
        }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
        }

//         @Override
//         public void setContext(Context context) {
//         }
    }

    /**
     * Listener whose constructor deliberately throws an exception.
     */
    public static class ThrowingCtorListener implements StatusListener {

        public ThrowingCtorListener() {
            throw new RuntimeException("Constructor failure");
        }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
        }

//         @Override
//         public void setContext(Context context) {
//         }
    }

    /**
     * Listener with a static initializer that throws.
     */
    public static class FaultyStaticInitListener implements StatusListener {

        static {
            if (true) {
                throw new RuntimeException("Static init failure");
            }
        }

        public FaultyStaticInitListener() {
        }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
        }

//         @Override
//         public void setContext(Context context) {
//         }
    }

    /**
     * Interface extending StatusListener – cannot be instantiated.
     */
    public interface MyListenerInterface extends StatusListener {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context for each test.
        context = new ContextBase();
        statusManager = context.getStatusManager();
        // Ensure the system property does not interfere with the test.
        System.clearProperty(PROP_KEY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the system property after each test to avoid side‑effects.
        System.clearProperty(PROP_KEY);
        // Reset any custom SecurityManager that a test may have installed.
        if (System.getSecurityManager() != null) {
            System.setSecurityManager(null);
        }
    }

    @Test
    void installIfAskedAddsListenerWhenPropertyIsSet() {
        // GIVEN: the system property points to a concrete StatusListener implementation.
        System.setProperty(PROP_KEY, OnConsoleStatusListener.class.getName());
        // WHEN: the helper method is invoked.
        StatusListenerConfigHelper.installIfAsked(context);
        // THEN: exactly one listener of the requested type should be registered and started.
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size(), "Expected a single status listener to be added");
        StatusListener listener = listeners.get(0);
        assertTrue(listener instanceof OnConsoleStatusListener, "Listener should be an instance of OnConsoleStatusListener");
        // The listener should have been started by the helper.
        assertTrue(((OnConsoleStatusListener) listener).isStarted(), "The added OnConsoleStatusListener should be started");
    }

    @Test
    void installIfAskedDoesNothingWhenPropertyIsMissingOrEmpty() {
        // GIVEN: no system property is defined (already cleared in @BeforeEach).
        // WHEN: the helper method is invoked.
        StatusListenerConfigHelper.installIfAsked(context);
        // THEN: no listeners should be added.
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertTrue(listeners.isEmpty(), "No status listeners should be added when property is absent");
        // GIVEN: property is set to an empty string.
        System.setProperty(PROP_KEY, "");
        // WHEN: invoke again.
        StatusListenerConfigHelper.installIfAsked(context);
        // THEN: still no listeners should be added.
        listeners = statusManager.getCopyOfStatusListenerList();
        assertTrue(listeners.isEmpty(), "No status listeners should be added when property is empty");
    }

    @Test
    void installIfAskedThrowsWhenSystemPropertyPointsToNonExistentClass() {
        System.setProperty(PROP_KEY, "com.example.DoesNotExist");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StatusListenerConfigHelper.installIfAsked(context), "Expected a RuntimeException when the class cannot be found");
        assertTrue(ex.getCause() instanceof ClassNotFoundException, "Root cause should be ClassNotFoundException");
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "No listeners should be added on failure");
    }

    @Test
    void installIfAskedThrowsWhenSystemPropertyPointsToNonStatusListenerClass() {
        System.setProperty(PROP_KEY, String.class.getName());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
        assertTrue(ex.getCause() instanceof ClassCastException, "Root cause should be ClassCastException");
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "Context must remain unchanged");
    }

    @Test
    void installIfAskedThrowsWhenListenerHasNoPublicNoArgConstructor() {
        System.setProperty(PROP_KEY, ListenerWithoutNoArg.class.getName());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
        // The exact cause may be InstantiationException or IllegalAccessException.
        assertTrue(ex.getCause() instanceof InstantiationException || ex.getCause() instanceof IllegalAccessException, "Root cause should indicate inability to instantiate");
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "No listener should be added");
    }

    @Test
    void installIfAskedThrowsWhenListenerIsAbstract() {
        System.setProperty(PROP_KEY, AbstractListener.class.getName());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
        assertTrue(ex.getCause() instanceof InstantiationException, "Root cause should be InstantiationException for abstract class");
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "Context should stay unchanged");
    }

    @Test
    void installIfAskedAddsMultipleListenersOnRepeatedCalls() {
        System.setProperty(PROP_KEY, OnConsoleStatusListener.class.getName());
        // first call
        StatusListenerConfigHelper.installIfAsked(context);
        // second call
        StatusListenerConfigHelper.installIfAsked(context);
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertEquals(2, listeners.size(), "Two listeners should be present after invoking installIfAsked twice");
        listeners.forEach(l -> assertTrue(l instanceof OnConsoleStatusListener, "Both listeners must be OnConsoleStatusListener instances"));
    }

    @Test
    void installIfAskedPropagatesSecurityExceptionWhenPropertyAccessIsDenied() {
        // Install a SecurityManager that denies read access to the specific key.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                /* allow everything else */
            }

            @Override
            public void checkPropertyAccess(String key) {
                if (PROP_KEY.equals(key)) {
                    throw new SecurityException("Access denied for property " + key);
                }
            }
        });
        SecurityException se = assertThrows(SecurityException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
        assertEquals("Access denied for property " + PROP_KEY, se.getMessage());
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "No listeners should be added when property read fails");
    }

    @Test
    void installIfAskedThrowsWhenListenerHasPrivateNoArgConstructor() {
        System.setProperty(PROP_KEY, PrivateCtorListener.class.getName());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
        assertTrue(ex.getCause() instanceof IllegalAccessException, "Root cause should be IllegalAccessException due to private constructor");
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "Listener list must stay empty");
    }

    @Test
    void installIfAskedThrowsWhenPropertyPointsToInterface() {
        System.setProperty(PROP_KEY, MyListenerInterface.class.getName());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
        assertTrue(ex.getCause() instanceof InstantiationException, "Root cause should be InstantiationException for interface");
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "No listener should be added");
    }

    @Test
    void installIfAskedThrowsWhenListenerConstructorThrowsException() {
        System.setProperty(PROP_KEY, ThrowingCtorListener.class.getName());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
        assertTrue(ex.getCause() instanceof InvocationTargetException, "Root cause should be InvocationTargetException wrapping the constructor exception");
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "Context must remain unchanged");
    }

    @Test
    void installIfAskedPropagatesExceptionFromContextAddStatusListener(@Mock StatusManager mockStatusManager) {
        // Build a mock Context that delegates to the mocked StatusManager.
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Simulate exception when the helper tries to add the listener.
        doThrow(new IllegalStateException("addStatusListener failed")).when(mockStatusManager).add(any(StatusListener.class));
        System.setProperty(PROP_KEY, OnConsoleStatusListener.class.getName());
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> StatusListenerConfigHelper.installIfAsked(mockContext));
        assertEquals("addStatusListener failed", ise.getMessage());
    }

    @Test
    void installIfAskedThrowsWhenListenerHasFaultyStaticInitializer() {
        System.setProperty(PROP_KEY, FaultyStaticInitListener.class.getName());
        // Class loading triggers ExceptionInInitializerError.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
        assertTrue(ex.getCause() instanceof ExceptionInInitializerError, "Root cause should be ExceptionInInitializerError from static init");
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "No listener should be added");
    }

    @Test
    void installIfAskedThrowsNullPointerExceptionWhenContextIsNull() {
        System.setProperty(PROP_KEY, OnConsoleStatusListener.class.getName());
        assertThrows(NullPointerException.class, () -> StatusListenerConfigHelper.installIfAsked(null), "Calling installIfAsked with a null Context should throw NPE");
    }
}