package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Stack;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class IfModelHandler_postHandle_Test {

    private static Context mockContext;

    private IfModelHandler handler;

    private ModelInterpretationContext mic;

    @BeforeAll
    static void setupBeforeAll() {
        // a mock Context is sufficient for the MIC – no real behaviour is required
        mockContext = mock(Context.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh handler (spied so we can verify protected addError/addWarn calls)
        handler = Mockito.spy(new IfModelHandler(mockContext));
        // a fresh ModelInterpretationContext for every test
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    void postHandle_whenModelStackEmpty_addsErrorAndReturns() throws ModelHandlerException {
        // GIVEN – the model stack is empty (default state of a new MIC)
        // WHEN
        handler.postHandle(mic, mock(Model.class));
        // THEN – an error should be recorded and the method should return early
        verify(handler).addError("Unexpected unexpected empty model stack.");
        assertTrue(mic.isModelStackEmpty(), "Model stack should remain empty");
        verify(handler, never()).addWarn(anyString());
    }

    @Test
    void postHandle_whenTopOfStackIsNotIfModel_addsWarn() throws ModelHandlerException {
        // GIVEN – a non‑IfModel object on top of the model stack
        Object someOtherObject = new Object();
        Stack<Object> modelStack = getModelStack(mic);
        modelStack.push(someOtherObject);
        // Also set the handler's ifModel field to a distinct IfModel instance.
        IfModel expectedIfModel = new IfModel();
        // package‑private field – we can set it via reflection as well
        try {
            Field f = IfModelHandler.class.getDeclaredField("ifModel");
            f.setAccessible(true);
            f.set(handler, expectedIfModel);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        // WHEN
        handler.postHandle(mic, mock(Model.class));
        // THEN – a warning should be logged and the stack should stay unchanged
        verify(handler).addWarn((("The object [" + someOtherObject) + "] on the top the of the stack is not the expected [") + expectedIfModel);
        verify(handler, never()).addError(anyString());
        assertEquals(1, modelStack.size(), "Stack size must stay unchanged");
    }

    @Test
    void postHandle_whenTopOfStackIsIfModel_popsModel() throws ModelHandlerException {
        // GIVEN – an IfModel instance on top of the model stack
        IfModel ifModel = new IfModel();
        Stack<Object> modelStack = getModelStack(mic);
        modelStack.push(ifModel);
        // make the handler reference the same IfModel instance
        try {
            Field f = IfModelHandler.class.getDeclaredField("ifModel");
            f.setAccessible(true);
            f.set(handler, ifModel);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        // WHEN
        handler.postHandle(mic, mock(Model.class));
        // THEN – the model should be popped, leaving the stack empty and no warnings/errors
        verify(handler, never()).addError(anyString());
        verify(handler, never()).addWarn(anyString());
        assertTrue(mic.isModelStackEmpty(), "Model stack should be empty after pop");
    }

    /**
     * Group: postHandle – null ModelInterpretationContext
     *
     * <p>Passing a {@code null} {@link ModelInterpretationContext} must result in a
     * {@link NullPointerException} because the method dereferences the argument
     * immediately.
     */
    @Test
    void postHandle_whenMicIsNull_throwsNullPointerException() {
        // GIVEN – a null ModelInterpretationContext
        ModelInterpretationContext nullMic = null;
        Model dummyModel = mock(Model.class);
        // WHEN / THEN – expect NPE
        assertThrows(NullPointerException.class, () -> handler.postHandle(nullMic, dummyModel), "Calling postHandle with a null MIC should throw NullPointerException");
    }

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
