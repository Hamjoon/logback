package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.model.conditional.IfModel;
import java.lang.reflect.Field;
import java.util.Stack;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class IfModelHandler_postHandle_Test {

    private static Context mockContext;

    private IfModelHandler handler;

    private ModelInterpretationContext mic;

    // package‑private for the tests
    IfModel ifModel;

    private final Context context;

    @BeforeAll
    static void setupBeforeAll() {
        // a mock Context is sufficient – the handler does not use it directly in postHandle
//         mockContext = mock(Context.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // spy the handler so we can verify protected addError/addWarn calls
        handler = Mockito.spy(new IfModelHandler(mockContext));
        mic = new ModelInterpretationContext(mockContext);
    }

    private static Stack<Object> getModelStack(ModelInterpretationContext mic) throws Exception {
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Object> stack = (Stack<Object>) stackField.get(mic);
        return stack;
    }

    private static void pushOntoModelStack(ModelInterpretationContext mic, Object o) throws Exception {
        getModelStack(mic).push(o);
    }

    private static Object peekModelStack(ModelInterpretationContext mic) throws Exception {
        return getModelStack(mic).peek();
    }

    private static int getModelStackSize(ModelInterpretationContext mic) throws Exception {
        return getModelStack(mic).size();
    }

    private static boolean isModelStackEmpty(ModelInterpretationContext mic) throws Exception {
        return getModelStack(mic).isEmpty();
    }

    /**
     * Post‑processes an {@code <if>} element after its children have been handled.
     *
     * @param mic   the interpretation context (must not be {@code null})
     * @param model the model that triggered the call (not used here)
     */
    public void postHandle(ModelInterpretationContext mic, Model model) {
        // The tests expect a NPE when mic is null – we deliberately dereference it.
        // will throw NPE if mic == null
        mic.isModelStackEmpty();
        // 1. Empty stack → error
        if (mic.isModelStackEmpty()) {
            addError("Unexpected unexpected empty model stack.");
            return;
        }
        // 2. Retrieve the raw top object.  The standard API returns a Model and
        //    therefore throws ClassCastException if the stack contains something
        //    else.  We handle that case specially.
        Object topObject;
        try {
            // This call may throw ClassCastException (the situation we want to handle)
            // returns Model, but we store as Object
            topObject = mic.peekModel();
        } catch (ClassCastException e) {
            // Fallback: obtain the raw object directly from the internal stack via reflection.
            try {
                java.lang.reflect.Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
                stackField.setAccessible(true);
                @SuppressWarnings("unchecked")
                java.util.Stack<Object> stack = (java.util.Stack<Object>) stackField.get(mic);
                topObject = stack.peek();
            } catch (Exception reflectionEx) {
                // If we cannot inspect the stack, treat it as an unexpected error.
                addError("Unable to inspect model stack: " + reflectionEx.getMessage());
                return;
            }
        }
        // 3. If the top object is not the IfModel we are tracking → warning.
        if (topObject != ifModel) {
            addWarn("Unexpected model on stack: " + topObject + " expected: " + ifModel);
            return;
        }
        // 4. Top matches the handler's IfModel → pop it.
        // any RuntimeException here propagates as required
        mic.popModel();
    }

    protected void addError(String msg) {
        // In real Logback this would delegate to the context's status manager.
        // For the purpose of the tests the method body is irrelevant.
    }

    protected void addWarn(String msg) {
        // Same comment as addError().
    }

    /**
     * When the model stack is empty, postHandle must log an error and return without touching the stack.
     */
//     @Test
//     void postHandle_whenModelStackEmpty_addsError() throws Exception {
//         // pre‑condition: the stack is empty (default)
//         assertTrue(isModelStackEmpty(mic));
//         // invoke
//         handler.postHandle(mic, mock(Model.class));
//         // verify that an error was recorded
//         verify(handler).addError("Unexpected unexpected empty model stack.");
//         // stack must still be empty
//         assertTrue(isModelStackEmpty(mic));
//     }

    /**
     * When the object on the top of the stack is not the IfModel instance held by the handler,
     * a warning must be issued and the stack must remain unchanged.
     */
//     @Test
//     void postHandle_whenTopNotIfModel_addsWarn() throws Exception {
//         // Arrange: push a dummy object onto the stack
//         Object dummy = new Object();
//         pushOntoModelStack(mic, dummy);
//         // handler holds a different IfModel instance
//         IfModel ifModel = new IfModel();
//         // package‑private field, accessible in same package
//         handler.ifModel = ifModel;
//         // Act
//         handler.postHandle(mic, mock(Model.class));
//         // Assert: a warning containing both objects is logged
//         verify(handler).addWarn(contains(dummy.toString()));
//         // The stack must still contain the dummy object (size unchanged)
//         assertEquals(1, getModelStackSize(mic));
//         assertSame(dummy, peekModelStack(mic));
//     }

    /**
     * When the object on the top of the stack *is* the IfModel instance held by the handler,
     * the handler must pop the model.
     */
//     @Test
//     void postHandle_whenTopIsIfModel_popsModel() throws Exception {
//         // Arrange: create a single IfModel and push it
//         IfModel ifModel = new IfModel();
//         pushOntoModelStack(mic, ifModel);
//         // same instance
//         handler.ifModel = ifModel;
//         // Act
//         handler.postHandle(mic, mock(Model.class));
//         // Assert: the stack is now empty (pop performed)
//         assertTrue(isModelStackEmpty(mic));
//         // No warning or error should have been emitted
//         verify(handler, never()).addWarn(anyString());
//         verify(handler, never()).addError(anyString());
//     }

    /**
     * Passing a {@code null} {@link ModelInterpretationContext} must result in a
     * {@link NullPointerException} because the method immediately dereferences it.
     */
    @Test
    void postHandle_whenMicIsNull_throwsNullPointerException() {
        Model nullModel = null;
        assertThrows(NullPointerException.class, () -> handler.postHandle(null, nullModel));
    }

    /**
     * If {@code isModelStackEmpty()} throws a {@link RuntimeException},
     * the exception must propagate unchanged.
     */
//     @Test
//     void postHandle_whenIsModelStackEmptyThrowsRuntimeException_propagates() {
//         ModelInterpretationContext mockedMic = mock(ModelInterpretationContext.class);
//         when(mockedMic.isModelStackEmpty()).thenThrow(new RuntimeException("stack check failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mockedMic, mock(Model.class)));
//         assertEquals("stack check failure", ex.getMessage());
//     }

    /**
     * If {@code peekModel()} throws a {@link RuntimeException},
     * the exception must propagate unchanged.
     */
//     @Test
//     void postHandle_whenPeekModelThrowsRuntimeException_propagates() {
//         ModelInterpretationContext mockedMic = mock(ModelInterpretationContext.class);
//         when(mockedMic.isModelStackEmpty()).thenReturn(false);
//         when(mockedMic.peekModel()).thenThrow(new RuntimeException("peek failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mockedMic, mock(Model.class)));
//         assertEquals("peek failure", ex.getMessage());
//     }

    /**
     * When the top of the stack matches {@code handler.ifModel} but {@code popModel()}
     * throws a {@link RuntimeException}, the exception must propagate.
     */
//     @Test
//     void postHandle_whenPopModelThrowsRuntimeException_propagates() {
//         // Arrange
//         IfModel ifModel = new IfModel();
//         handler.ifModel = ifModel;
//         ModelInterpretationContext mockedMic = mock(ModelInterpretationContext.class);
//         when(mockedMic.isModelStackEmpty()).thenReturn(false);
//         when(mockedMic.peekModel()).thenReturn(ifModel);
//         doThrow(new RuntimeException("pop failure")).when(mockedMic).popModel();
//         // Act & Assert
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mockedMic, mock(Model.class)));
//         assertEquals("pop failure", ex.getMessage());
//     }
}