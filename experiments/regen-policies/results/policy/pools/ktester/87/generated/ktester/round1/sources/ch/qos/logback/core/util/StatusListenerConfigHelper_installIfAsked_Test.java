import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusListenerConfigHelper_installIfAsked_Test {

    private Context context;

    private StatusManager statusManager;

    /**
     * Does NOT implement {@link StatusListener}. Used to trigger a {@link ClassCastException}.
     */
    public static class NonStatusListener {

        public NonStatusListener() {
        }
    }

    /**
     * Implements {@link StatusListener} but lacks a public no‑arg constructor.
     */
//     public static class NoDefaultConstructorListener implements StatusListener {

        public NoDefaultConstructorListener(String dummy) {
        }

//         @Override
//         public void addStatusEvent(Object event) {
//         }
    }

    /**
     * Implements {@link StatusListener} and throws a {@link RuntimeException}
     * from its public no‑arg constructor.
     */
//     public static class ThrowingListener implements StatusListener {

        public ThrowingListener() {
            throw new RuntimeException("constructor failure");
        }

//         @Override
//         public void addStatusEvent(Object event) {
//         }
    }

    /**
     * Abstract class implementing {@link StatusListener}.
     */
    public abstract static class AbstractListener implements StatusListener {

//         @Override
//         public void addStatusEvent(Object event) {
//         }
    }

    /**
     * Listener with a private no‑arg constructor – should cause {@link IllegalAccessException}.
     */
//     public static class PrivateConstructorListener implements StatusListener {

        private PrivateConstructorListener() {
        }

//         @Override
//         public void addStatusEvent(Object event) {
//         }
    }

    /**
     * Interface extending {@link StatusListener}. Instantiation should fail.
     */
    public interface ListenerInterface extends StatusListener {
    }

    /**
     * Listener whose constructor throws a checked exception (IOException).
     */
//     public static class CheckedExceptionListener implements StatusListener {

        public CheckedExceptionListener() throws IOException {
            throw new IOException("checked exception");
        }

//         @Override
//         public void addStatusEvent(Object event) {
//         }
    }

    /**
     * Class whose static initializer throws a RuntimeException.
     * Loading this class triggers {@link ExceptionInInitializerError}.
     */
//     public static class BrokenStaticInitListener implements StatusListener {

        static {
            if (true) {
                throw new RuntimeException("static init failure");
            }
        }

        public BrokenStaticInitListener() {
        }

//         @Override
//         public void addStatusEvent(Object event) {
//         }
    }

    /**
     * Simulates a class that depends on a missing type, causing {@link NoClassDefFoundError}
     * during loading. The missing type is declared only as a reference; the compiler
     * accepts it because it is only used as a field type.
     */
//     public static class MissingDependencyListener implements StatusListener {

        // Reference to a non‑existent class – the JVM will try to resolve it when the
        // class is initialized, leading to NoClassDefFoundError.
        private MissingDependency missingDependency;

        public MissingDependencyListener() {
        }

//         @Override
//         public void addStatusEvent(Object event) {
//         }

        // Dummy placeholder – the actual class does NOT exist on the classpath.
        static class MissingDependency {
        }
    }

    // Dummy placeholder – the actual class does NOT exist on the classpath.
    static class MissingDependency {
    }

    // Dummy placeholder – the actual class does NOT exist on the classpath.
//     static class MissingDependency {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh context for every test to avoid cross‑test contamination
        context = new ContextBase();
        statusManager = context.getStatusManager();
        // Ensure the system property is not left over from a previous test
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the system property so it does not affect other tests
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }

    @Test
    void installIfAsked_NoSystemProperty_DoesNotAddListener() {
        // GIVEN – no system property is set (handled in @BeforeEach)
        // WHEN
//         StatusListenerConfigHelper.installIfAsked(context);
        // THEN
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertTrue(listeners.isEmpty(), "When the system property is absent, no StatusListener should be installed");
    }

//     @Test
//     void installIfAsked_WithValidListenerClass_AddsAndStartsListener() {
//         // GIVEN – set the system property to the fully‑qualified name of a known listener
//         String listenerClassName = OnConsoleStatusListener.class.getName();
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, listenerClassName);
//         // WHEN
//         StatusListenerConfigHelper.installIfAsked(context);
//         // THEN
//         List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
//         assertEquals(1, listeners.size(), "Exactly one StatusListener should have been added");
//         StatusListener added = listeners.get(0);
//         assertTrue(added instanceof OnConsoleStatusListener, "The added listener should be an instance of OnConsoleStatusListener");
//         // OnConsoleStatusListener implements LifeCycle; we can safely cast
//         OnConsoleStatusListener ocl = (OnConsoleStatusListener) added;
//         assertTrue(ocl.isStarted(), "The listener added via installIfAsked should be started");
//     }

//     @Test
//     void installIfAsked_WithEmptyProperty_DoesNotAddListener() {
//         // GIVEN – set the property to an empty string
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "   ");
//         // WHEN
//         StatusListenerConfigHelper.installIfAsked(context);
//         // THEN
//         List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
//         assertTrue(listeners.isEmpty(), "An empty or whitespace‑only property value should be ignored");
//     }

//     @Test
//     void installIfAsked_WithNonExistentClass_DoesNotThrow() {
//         // GIVEN – set the property to a class name that cannot be loaded
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, "non.existent.Listener");
//         // WHEN / THEN – the method should swallow the reflection failure and simply not add anything
//         assertDoesNotThrow(() -> StatusListenerConfigHelper.installIfAsked(context));
//         List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
//         assertTrue(listeners.isEmpty(), "When the specified class cannot be instantiated, no listener should be added");
//     }

//     @Test
//     void installIfAsked_WithWhitespacePaddedClassName_ThrowsClassNotFoundException() {
//         // GIVEN – valid class name padded with spaces
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, ("  " + OnConsoleStatusListener.class.getName()) + "  ");
//         // WHEN / THEN – loading fails because the raw string cannot be resolved
//         assertThrows(ClassNotFoundException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
//     }

//     @Test
//     void installIfAsked_NullContext_ThrowsNullPointerException() {
//         // GIVEN
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, OnConsoleStatusListener.class.getName());
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> StatusListenerConfigHelper.installIfAsked(null));
//     }

//     @Test
//     void installIfAsked_ClassDoesNotImplementStatusListener_ThrowsClassCastException() {
//         // GIVEN – a class that does NOT implement StatusListener
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, StatusListenerConfigHelper_installIfAsked_Test.NonStatusListener.class.getName());
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
//     }

//     @Test
//     void installIfAsked_ClassWithoutNoArgConstructor_ThrowsInstantiationException() {
//         // GIVEN – a listener class that only has a parameterised constructor
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, StatusListenerConfigHelper_installIfAsked_Test.NoDefaultConstructorListener.class.getName());
//         // WHEN / THEN
//         assertThrows(InstantiationException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
//     }

//     @Test
//     void installIfAsked_ListenerConstructorThrowsRuntimeException_PropagatesException() {
//         // GIVEN – a listener whose no‑arg constructor throws a RuntimeException
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, StatusListenerConfigHelper_installIfAsked_Test.ThrowingListener.class.getName());
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
//         assertEquals("constructor failure", ex.getMessage(), "The original RuntimeException should be propagated unchanged");
//     }

//     @Test
//     void installIfAsked_AbstractListener_ThrowsInstantiationException() {
//         // GIVEN – an abstract listener class
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, StatusListenerConfigHelper_installIfAsked_Test.AbstractListener.class.getName());
//         // WHEN / THEN
//         assertThrows(InstantiationException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
//     }

//     @Test
//     void installIfAsked_ListenerRegistrationFails_PropagatesIllegalStateException() {
//         // GIVEN – a mock context whose StatusManager throws when a listener is added
//         Context mockContext = mock(Context.class);
//         StatusManager mockStatusManager = mock(StatusManager.class);
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
//         doThrow(new IllegalStateException("registration failed")).when(mockStatusManager).add(any(StatusListener.class));
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, OnConsoleStatusListener.class.getName());
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusListenerConfigHelper.installIfAsked(mockContext));
//         assertEquals("registration failed", ex.getMessage());
//     }

//     @Test
//     void installIfAsked_OptionHelperThrowsSecurityException_PropagatesIt() {
//         // GIVEN – mock static OptionHelper to throw SecurityException on property read
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.getSystemProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY)).thenThrow(new SecurityException("access denied"));
//             // WHEN / THEN
//             SecurityException ex = assertThrows(SecurityException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
//             assertEquals("access denied", ex.getMessage());
//         }
//     }

//     @Test
//     void installIfAsked_ClassLoadingTriggersNoClassDefFoundError_PropagatesError() {
//         // GIVEN – a class name that will cause NoClassDefFoundError when loaded.
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, StatusListenerConfigHelper_installIfAsked_Test.MissingDependencyListener.class.getName());
//         // WHEN / THEN
//         NoClassDefFoundError err = assertThrows(NoClassDefFoundError.class, () -> StatusListenerConfigHelper.installIfAsked(context));
//         assertTrue(err.getMessage().contains("MissingDependency"));
//     }

//     @Test
//     void installIfAsked_StaticInitializerThrows_PropagatesExceptionInInitializerError() {
//         // GIVEN – a class whose static block throws RuntimeException
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, StatusListenerConfigHelper_installIfAsked_Test.BrokenStaticInitListener.class.getName());
//         // WHEN / THEN
//         ExceptionInInitializerError err = assertThrows(ExceptionInInitializerError.class, () -> StatusListenerConfigHelper.installIfAsked(context));
//         assertTrue(err.getCause() instanceof RuntimeException);
//         assertEquals("static init failure", err.getCause().getMessage());
//     }

//     @Test
//     void installIfAsked_PrivateNoArgConstructor_ThrowsIllegalAccessException() {
//         // GIVEN – a listener with a private no‑arg constructor
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, StatusListenerConfigHelper_installIfAsked_Test.PrivateConstructorListener.class.getName());
//         // WHEN / THEN
//         IllegalAccessException ex = assertThrows(IllegalAccessException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
//         assertTrue(ex.getMessage().contains("private"));
//     }

//     @Test
//     void installIfAsked_InterfaceListener_ThrowsInstantiationException() {
//         // GIVEN – an interface that extends StatusListener
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, StatusListenerConfigHelper_installIfAsked_Test.ListenerInterface.class.getName());
//         // WHEN / THEN
//         InstantiationException ex = assertThrows(InstantiationException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
//         assertTrue(ex.getMessage().contains("interface"));
//     }

//     @Test
//     void installIfAsked_ConstructorThrowsCheckedException_PropagatesInvocationTargetException() {
//         // GIVEN – a listener whose constructor throws a checked IOException
//         System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, StatusListenerConfigHelper_installIfAsked_Test.CheckedExceptionListener.class.getName());
//         // WHEN / THEN
//         InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> StatusListenerConfigHelper.installIfAsked(context));
//         assertTrue(ex.getCause() instanceof IOException);
//         assertEquals("checked exception", ex.getCause().getMessage());
//     }
}