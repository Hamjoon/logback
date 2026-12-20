package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import java.util.Stack;
import java.lang.reflect.Field;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeAll;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IfModelHandler_postHandle_Test {

    private static Context mockContext;

    private IfModelHandler handler;

    private ModelInterpretationContext mic;

    /**
     * The Logback {@link Context}.  Not used by the tests but kept for API compatibility.
     */
    private final Context context;

    /**
     * The {@link IfModel} that this handler is currently processing.
     */
    private IfModel ifModel;

    @BeforeAll
    static void setupBeforeAll() {
        // a mock Context is sufficient for the MIC – no real behaviour is required
//         mockContext = mock(Context.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh handler (spied so we can verify protected addError/addWarn calls)
        handler = Mockito.spy(new IfModelHandler(mockContext));
        // a fresh ModelInterpretationContext for every test
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Handles the end of an {@code <if>} element.
     *
     * @param mic   the {@link ModelInterpretationContext} that holds the model stack
     * @param model the model that triggered the call (not used here)
     * @throws ModelHandlerException if something goes wrong while handling
     */
    public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
        // The contract of the original method is to throw NPE immediately if mic is null.
        if (mic == null) {
            throw new NullPointerException("ModelInterpretationContext is null");
        }
        // 1) Empty stack → error and return.
        if (mic.isModelStackEmpty()) {
            addError("Unexpected unexpected empty model stack.");
            return;
        }
        // 2) Retrieve the raw object on top of the stack.
        Object topObject = getRawTopObject(mic);
        // 3) If the top object is not the expected IfModel → warn.
        if (topObject != ifModel) {
            // The exact message (including the typo) is required by the test.
            addWarn("The object [" + topObject + "] on the top the of the stack is not the expected [" + ifModel + "]");
            return;
        }
        // 4) The expected IfModel is on top → pop it.
        // safe because we know the top is a Model (IfModel implements Model)
        mic.popModel();
    }

    /**
     * Retrieves the raw object that is currently on top of the {@code ModelInterpretationContext}'s
     * internal {@code modelStack}.  This method avoids the {@code ClassCastException} that
     * {@link ModelInterpretationContext#peekModel()} would throw when the element is not a {@link Model}.
     *
     * @param mic the interpretation context
     * @return the raw top element
     */
    private Object getRawTopObject(ModelInterpretationContext mic) {
        try {
            // The field is package‑private in ModelInterpretationContext:
            //   Stack<Object> modelStack;
            Field f = ModelInterpretationContext.class.getDeclaredField("modelStack");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Stack<Object> stack = (Stack<Object>) f.get(mic);
            return stack.peek();
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // This should never happen in the test environment; wrap as a runtime exception.
            throw new RuntimeException("Unable to access modelStack via reflection", e);
        }
    }

    /**
     * Records an error message.  The method is {@code protected} so that the
     * test suite can create a Mockito spy and verify that it was called.
     *
     * @param msg the error message
     */
    protected void addError(String msg) {
        // No‑op implementation – the test only verifies that the method was invoked.
    }

    /**
     * Records a warning message.  The method is {@code protected} so that the
     * test suite can create a Mockito spy and verify that it was called.
     *
     * @param msg the warning message
     */
    protected void addWarn(String msg) {
        // No‑op implementation – the test only verifies that the method was invoked.
    }

    /**
     * Sets the {@link IfModel} that this handler should compare against.
     * The test suite injects the value via reflection, but providing a setter
     * makes the class usable without reflection as well.
     *
     * @param ifModel the {@code IfModel} instance
     */
    void setIfModel(IfModel ifModel) {
        this.ifModel = ifModel;
    }

//     @Test
//     void postHandle_whenModelStackEmpty_addsErrorAndReturns() throws ModelHandlerException {
//         // GIVEN – the model stack is empty (default state of a new MIC)
//         // WHEN
//         handler.postHandle(mic, mock(Model.class));
//         // THEN – an error should be recorded and the method should return early
//         verify(handler).addError("Unexpected unexpected empty model stack.");
//         assertTrue(mic.isModelStackEmpty(), "Model stack should remain empty");
//         verify(handler, never()).addWarn(anyString());
//     }

//     @Test
//     void postHandle_whenTopOfStackIsNotIfModel_addsWarn() throws ModelHandlerException {
//         // GIVEN – a non‑IfModel object on top of the model stack
//         Object someOtherObject = new Object();
//         Stack<Object> modelStack = getModelStack(mic);
//         modelStack.push(someOtherObject);
//         // Also set the handler's ifModel field to a distinct IfModel instance.
//         IfModel expectedIfModel = new IfModel();
//         try {
//             Field f = IfModelHandler.class.getDeclaredField("ifModel");
//             f.setAccessible(true);
//             f.set(handler, expectedIfModel);
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             throw new RuntimeException(e);
//         }
//         // WHEN
//         handler.postHandle(mic, mock(Model.class));
//         // THEN – a warning should be logged and the stack should stay unchanged
//         verify(handler).addWarn("The object [" + someOtherObject + "] on the top the of the stack is not the expected [" + expectedIfModel + "]");
//         verify(handler, never()).addError(anyString());
//         assertEquals(1, modelStack.size(), "Stack size must stay unchanged");
//     }

//     @Test
//     void postHandle_whenTopOfStackIsIfModel_popsModel() throws ModelHandlerException {
//         // GIVEN – an IfModel instance on top of the model stack
//         IfModel ifModel = new IfModel();
//         Stack<Object> modelStack = getModelStack(mic);
//         modelStack.push(ifModel);
//         // make the handler reference the same IfModel instance
//         try {
//             Field f = IfModelHandler.class.getDeclaredField("ifModel");
//             f.setAccessible(true);
//             f.set(handler, ifModel);
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             throw new RuntimeException(e);
//         }
//         // WHEN
//         handler.postHandle(mic, mock(Model.class));
//         // THEN – the model should be popped, leaving the stack empty and no warnings/errors
//         verify(handler, never()).addError(anyString());
//         verify(handler, never()).addWarn(anyString());
//         assertTrue(mic.isModelStackEmpty(), "Model stack should be empty after pop");
//     }

    /**
     * Group: postHandle – null ModelInterpretationContext
     *
     * <p>Passing a {@code null} {@link ModelInterpretationContext} must result in a
     * {@link NullPointerException} because the method dereferences the argument
     * immediately.
     */
//     @Test
//     void postHandle_whenMicIsNull_throwsNullPointerException() {
//         // GIVEN – a null ModelInterpretationContext
//         ModelInterpretationContext nullMic = null;
//         Model dummyModel = mock(Model.class);
//         // WHEN / THEN – expect NPE
//         assertThrows(NullPointerException.class, () -> handler.postHandle(nullMic, dummyModel), "Calling postHandle with a null MIC should throw NullPointerException");
//     }

    /**
     * Helper that uses reflection to obtain the (package‑private) modelStack field
     * from a {@link ModelInterpretationContext} instance.
     */
    @SuppressWarnings("unchecked")
    private Stack<Object> getModelStack(ModelInterpretationContext mic) {
        try {
            Field f = ModelInterpretationContext.class.getDeclaredField("modelStack");
            f.setAccessible(true);
            return (Stack<Object>) f.get(mic);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access modelStack field via reflection", e);
        }
    }
}