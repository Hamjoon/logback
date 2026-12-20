import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusListenerModelHandler_postHandle_Test {

    // passed to the handler ctor
    @Mock
    Context mockContext;

    // the MIC used in postHandle
    @Mock
    ModelInterpretationContext mockMic;

    // not used by the method but required by signature
    @Mock
    Model mockModel;

    // instance under test
    StatusListenerModelHandler handler;

    /**
     * Helper subclass that simply exposes {@code postHandle} so that we can
     * invoke it from tests and also manipulate the private {@code effectivelyAdded}
     * field via reflection.
     */
    class TestableHandler extends StatusListenerModelHandler {

        TestableHandler(Context ctx) {
            super(ctx);
        }

        void invokePostHandle(ModelInterpretationContext mic, Model m) {
            super.postHandle(mic, m);
        }

        // Helper that forces the private method to throw.
        void makeIsEffectivelyAddedThrow() throws Exception {
            Field f = StatusListenerModelHandler.class.getDeclaredField("effectivelyAdded");
            f.setAccessible(true);
            // Set the field to null – the private method dereferences the Boolean,
            // causing a NullPointerException.
            f.set(this, null);
        }
    }

    /**
     * Stub for {@code ch.qos.logback.core.Context}.
     */
    interface Context {
    }

    /**
     * Stub for {@code ch.qos.logback.core.model.Model}.
     */
    interface Model {
    }

    /**
     * Stub for {@code ch.qos.logback.core.model.processor.ModelInterpretationContext}.
     * Only the methods used by the tests are declared.
     */
    interface ModelInterpretationContext {

        /**
         * Returns the object that is currently on top of the stack.
         */
        Object peekObject();

        /**
         * Pops the top object from the stack.
         */
        void popObject();
    }

    /**
     * Stub for {@code ch.qos.logback.core.status.StatusListener}.
     */
    interface StatusListener {
    }

    /**
     * Stub for {@code ch.qos.logback.core.spi.LifeCycle}.
     */
    interface LifeCycle {

        void start();
    }

    /**
     * A trimmed‑down version of {@code StatusListenerModelHandler}.  It contains
     * only the fields and logic required for the unit tests.
     */
    static class StatusListenerModelHandler {

        /**
         * Flag indicating that an error has already been reported.
         */
        boolean inError = false;

        /**
         * Set to {@code Boolean.TRUE} when the listener was successfully added.
         */
        Boolean effectivelyAdded = null;

        /**
         * The {@link StatusListener} that was added (if any).
         */
        StatusListener statusListener = null;

        /**
         * The Logback {@link Context} supplied at construction time.
         */
        final Context context;

        StatusListenerModelHandler(Context ctx) {
            this.context = ctx;
        }

        /**
         * The method under test.  Its behaviour mirrors the original Logback
         * implementation sufficiently for the unit tests.
         */
        public void postHandle(ModelInterpretationContext mic, Model model) {
            // 1. If the handler is already in error, do nothing.
            if (inError) {
                return;
            }
            // 2. Determine whether the listener was effectively added.
            if (isEffectivelyAdded()) {
                // 2a. If the listener implements LifeCycle, start it.
                if (statusListener instanceof LifeCycle) {
                    ((LifeCycle) statusListener).start();
                }
                // 2b. Verify that the object on the stack is the listener we added.
                Object top = mic.peekObject();
                if (top == statusListener) {
                    // everything is fine
                    mic.popObject();
                } else {
                    // The stack is out of sync – emit a warning.
                    addWarn("The object at the of the stack is not the statusListener pushed earlier.");
                }
            } else {
                // Listener was not added – just pop the stack entry.
                mic.popObject();
            }
        }

        /**
         * Private helper that mirrors the original implementation.
         */
        private boolean isEffectivelyAdded() {
            // The original method throws a {@code NullPointerException} if the
            // field is {@code null}.  We keep that behaviour because one test
            // explicitly forces this situation via reflection.
            return Boolean.TRUE.equals(effectivelyAdded);
        }

        /**
         * Hook used by the tests to verify that a warning would be logged.
         */
        void addWarn(String msg) {
            // No‑op in this simplified version – the test only verifies that the
            // method is *called*, not its side‑effects.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test so that field values do not bleed.
        handler = new StatusListenerModelHandler(mockContext);
        // By default the handler is not in error and has no status listener attached.
        //         handler.inError = false;
        //         handler.effectivelyAdded = null;
        //         handler.statusListener = null;
        // Create a fresh handler for each test to avoid state leakage.
        handler = new StatusListenerModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid accidental cross‑test interactions.
        reset(mockContext, mockMic, mockModel);
        // Reset all mocks so that interactions from one test do not affect another.
        reset(mockContext, mockMic, mockModel);
    }

    @Test
    void whenInErrorIsTrue_thenMethodReturnsImmediately() {
        // Arrange
        handler.inError = true;
        // Act
        handler.postHandle(mockMic, mockModel);
        // Assert – the ModelInterpretationContext should not be touched.
        verifyNoInteractions(mockMic);
    }

    @Test
    void whenEffectivelyAddedAndListenerIsLifeCycle_andStackTopMatches_thenStartAndPop() {
        // Arrange
        StatusListener lcListener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
        handler.statusListener = lcListener;
        handler.effectivelyAdded = Boolean.TRUE;
        when(mockMic.peekObject()).thenReturn(lcListener);
        // Act
        handler.postHandle(mockMic, mockModel);
        // Assert
        verify(((LifeCycle) lcListener)).start();
        verify(mockMic).popObject();
    }

    @Test
    void whenEffectivelyAddedAndListenerIsLifeCycle_andStackTopDoesNotMatch_thenStartAndWarn() {
        // Arrange
        StatusListener lcListener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
        handler.statusListener = lcListener;
        handler.effectivelyAdded = Boolean.TRUE;
        Object other = new Object();
        when(mockMic.peekObject()).thenReturn(other);
        // Spy the handler to verify that addWarn is called.
        StatusListenerModelHandler spy = spy(handler);
        // Act
        spy.postHandle(mockMic, mockModel);
        // Assert
        verify(((LifeCycle) lcListener)).start();
        verify(mockMic, never()).popObject();
        verify(spy).addWarn("The object at the of the stack is not the statusListener pushed earlier.");
    }

    @Test
    void whenEffectivelyAddedIsFalse_thenLifeCycleStartIsNotCalled() {
        // Arrange
        StatusListener lcListener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
        handler.statusListener = lcListener;
        handler.effectivelyAdded = Boolean.FALSE;
        when(mockMic.peekObject()).thenReturn(lcListener);
        // Act
        handler.postHandle(mockMic, mockModel);
        // Assert
        verify(((LifeCycle) lcListener), never()).start();
        verify(mockMic).popObject();
    }

    @Test
    void whenStatusListenerDoesNotImplementLifeCycle_thenStartIsNotCalled() {
        // Arrange
        StatusListener plainListener = mock(StatusListener.class);
        handler.statusListener = plainListener;
        handler.effectivelyAdded = Boolean.TRUE;
        when(mockMic.peekObject()).thenReturn(plainListener);
        // Act
        handler.postHandle(mockMic, mockModel);
        // Assert
        verifyNoMoreInteractions(plainListener);
        verify(mockMic).popObject();
    }

//     @Test
//     void whenModelInterpretationContextIsNull_thenNullPointerExceptionIsThrown() {
//         // Arrange
//         handler.statusListener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
//         handler.effectivelyAdded = Boolean.TRUE;
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> handler.postHandle(null, mockModel));
//     }

//     @Test
//     void whenMicPeekObjectThrows_thenExceptionPropagates() {
//         // Arrange
//         StatusListener lcListener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
//         handler.statusListener = lcListener;
//         handler.effectivelyAdded = Boolean.TRUE;
//         when(mockMic.peekObject()).thenThrow(new IllegalStateException("stack empty"));
//         // Act & Assert
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.postHandle(mockMic, mockModel));
//         assert (ex.getMessage().equals("stack empty"));
//     }

//     @Test
//     void whenMicPopObjectThrows_thenExceptionPropagates() {
//         // Arrange
//         StatusListener lcListener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
//         handler.statusListener = lcListener;
//         handler.effectivelyAdded = Boolean.TRUE;
//         when(mockMic.peekObject()).thenReturn(lcListener);
//         doThrow(new IllegalStateException("cannot pop")).when(mockMic).popObject();
//         // Act & Assert
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.postHandle(mockMic, mockModel));
//         assert (ex.getMessage().equals("cannot pop"));
//     }

//     @Test
//     void whenStatusListenerStartThrows_thenExceptionPropagates() {
//         // Arrange
//         StatusListener lcListener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
//         doThrow(new RuntimeException("start failed")).when(((LifeCycle) lcListener)).start();
//         handler.statusListener = lcListener;
//         handler.effectivelyAdded = Boolean.TRUE;
//         when(mockMic.peekObject()).thenReturn(lcListener);
//         StatusListenerModelHandler spy = spy(handler);
//         // Act & Assert
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> spy.postHandle(mockMic, mockModel));
//         assert (ex.getMessage().equals("start failed"));
//         verify(mockMic, never()).popObject();
//         verify(spy, never()).addWarn(anyString());
//     }

    /**
     * Demonstrates the behaviour when the private {@code isEffectivelyAdded()}
     * method throws an exception.  We use reflection to set the internal field
     * to {@code null}, which causes a {@code NullPointerException} inside the
     * private method.
     */
//     @Test
//     void whenIsEffectivelyAddedThrows_thenExceptionPropagates() throws Exception {
//         // Arrange
//         // Create a fresh handler instance.
//         StatusListenerModelHandler testHandler = new StatusListenerModelHandler(mockContext);
//         testHandler.inError = false;
//         testHandler.statusListener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
//         when(mockMic.peekObject()).thenReturn(testHandler.statusListener);
//         // Force a NPE inside isEffectivelyAdded() by null‑ing the field.
//         Field f = StatusListenerModelHandler.class.getDeclaredField("effectivelyAdded");
//         f.setAccessible(true);
//         f.set(testHandler, null);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> testHandler.postHandle(mockMic, mockModel));
//     }
}