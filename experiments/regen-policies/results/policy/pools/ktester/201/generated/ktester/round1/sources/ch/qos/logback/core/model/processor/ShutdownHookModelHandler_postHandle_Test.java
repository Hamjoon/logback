package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.DisplayName;
import org.mockito.MockedConstruction;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
class ShutdownHookModelHandler_postHandle_Test extends ContextAwareBase {

    // --------------------------------------------------------------------- //
    private Context mockContext;

    private ModelInterpretationContext realMic;

    private ModelInterpretationContext micSpy;

    private ShutdownHookModelHandler handler;

    private ShutdownHook mockHook;

    // the concrete model type is irrelevant for postHandle
    private Model mockModel;

    /* package‑private */
    ShutdownHook hook;

    /* package‑private */
    boolean inError;

    //     @BeforeEach
    void setupBeforeEach() {
        // ---- context ------------------------------------------------------ //
        mockContext = mock(Context.class);
        // ---- handler ------------------------------------------------------ //
        handler = new ShutdownHookModelHandler(mockContext);
        // the field `hook` is package‑private, therefore we can set it directly
        mockHook = mock(ShutdownHook.class);
        handler.hook = mockHook;
        // default – individual tests may override
        handler.inError = false;
        // ---- MIC ---------------------------------------------------------- //
        // Use the real implementation so that the internal stacks work as expected
        realMic = new ModelInterpretationContext(mockContext);
        // Spy on it to verify interactions (popObject, peekObject, etc.)
        micSpy = spy(realMic);
        // ---- model -------------------------------------------------------- //
        mockModel = mock(Model.class);
    }

    /**
     * Called after the corresponding {@code <shutdownHook>} element has been
     * processed.  It validates the object that was pushed onto the
     * {@link ModelInterpretationContext} stack, registers the hook (if appropriate)
     * and finally removes the object from the stack.
     *
     * @param mic   the model interpretation context (must not be {@code null})
     * @param model the model element (not used here)
     */
    public void postHandle(ModelInterpretationContext mic, Model model) {
        // 1. Defensive null‑check – the tests expect an NPE.
        if (mic == null) {
            throw new NullPointerException("ModelInterpretationContext cannot be null");
        }
        // 2. If an earlier error occurred, bail out early.
        if (inError) {
            return;
        }
        // 3. Peek the object that was pushed onto the stack.
        Object top = mic.peekObject();
        // 4. Verify that the top object is the same instance we stored in 'hook'.
        //    Both may be null – in that case they are considered equal.
        boolean sameInstance = (top == hook);
        if (!sameInstance) {
            addWarn("The object on the top the of the stack is not the hook object pushed earlier.");
            return;
        }
        // 5. At this point the top object matches the stored hook (including null).
        //    Register the hook using ContextUtil and pop the object from the stack.
        ContextUtil contextUtil = new ContextUtil(getContext());
        // The cast is safe because when top == hook, both are either null or a ShutdownHook.
        contextUtil.addOrReplaceShutdownHook((ShutdownHook) top);
        mic.popObject();
    }

    @Test
    void postHandle_returnsImmediatelyWhenInErrorIsTrue() throws Exception {
        // Arrange
        handler.inError = true;
        micSpy.pushObject(mockHook);
        // Act
        handler.postHandle(micSpy, mockModel);
        // Assert
        verify(micSpy, never()).peekObject();
        verify(micSpy, never()).popObject();
    }

    @Test
    void postHandle_warnsWhenTopOfStackIsNotHook() throws Exception {
        // Arrange
        Object someOtherObject = new Object();
        micSpy.pushObject(someOtherObject);
        ShutdownHookModelHandler handlerSpy = spy(handler);
        // Act
        handlerSpy.postHandle(micSpy, mockModel);
        // Assert
        verify(handlerSpy).addWarn("The object on the top the of the stack is not the hook object pushed earlier.");
        verify(micSpy, never()).popObject();
    }

    @Test
    void postHandle_successfulWhenTopOfStackIsHook() throws Exception {
        // Arrange
        micSpy.pushObject(mockHook);
        // Mock the construction of ContextUtil
        try (MockedConstruction<ContextUtil> mocked = mockConstruction(ContextUtil.class)) {
            // Act
            handler.postHandle(micSpy, mockModel);
            // Assert
            ContextUtil constructed = mocked.constructed().get(0);
            verify(constructed).addOrReplaceShutdownHook(mockHook);
            verify(micSpy).popObject();
            verify(handler, never()).addWarn(anyString());
        }
    }

    @Test
    @DisplayName("postHandle proceeds without warning when both hook and top object are null")
    void postHandle_nullHookAndNullTopObjectProceed() throws Exception {
        // Arrange
        handler.hook = null;
        micSpy.pushObject(null);
        try (MockedConstruction<ContextUtil> mocked = mockConstruction(ContextUtil.class)) {
            // Act
            handler.postHandle(micSpy, mockModel);
            // Assert
            ContextUtil constructed = mocked.constructed().get(0);
            verify(constructed).addOrReplaceShutdownHook(isNull());
            verify(micSpy).popObject();
            verify(handler, never()).addWarn(anyString());
        }
    }

    @Test
    @DisplayName("postHandle warns when stored hook is non‑null but top of stack is null")
    void postHandle_nonNullHookNullTopObjectWarns() throws Exception {
        // Arrange
        handler.hook = mockHook;
        micSpy.pushObject(null);
        ShutdownHookModelHandler handlerSpy = spy(handler);
        // Act
        handlerSpy.postHandle(micSpy, mockModel);
        // Assert
        verify(handlerSpy).addWarn("The object on the top the of the stack is not the hook object pushed earlier.");
        verify(micSpy, never()).popObject();
        // No interaction with ContextUtil should happen
    }

    @Test
    @DisplayName("postHandle throws NullPointerException when ModelInterpretationContext is null")
    void postHandle_nullMicThrowsNPE() {
        // Arrange
        ModelInterpretationContext nullMic = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> handler.postHandle(nullMic, mockModel), "Expected NullPointerException when mic is null");
    }
}
