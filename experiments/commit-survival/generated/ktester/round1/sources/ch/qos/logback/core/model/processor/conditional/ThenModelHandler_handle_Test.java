package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import static ch.qos.logback.core.spi.ErrorCodes.MISSING_IF_EMPTY_MODEL_STACK;
import ch.qos.logback.core.spi.ContextAwareBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class ThenModelHandler_handle_Test extends ContextAwareBase {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mic;

    @Mock
    ThenModel thenModel;

    @Mock
    IfModel ifModel;

    @Mock
    Model someOtherModel;

    // real instance
    ThenModelHandler handler;

    // spy to verify protected addError calls
    ThenModelHandler handlerSpy;

    private final Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real handler and then spy it so that we can verify protected addError()
        handler = new ThenModelHandler(mockContext);
        handlerSpy = spy(handler);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test
        reset(mockContext, mic, thenModel, ifModel, someOtherModel);
    }

    /**
     * Process a {@link ThenModel}.
     *
     * @param mic   the model interpretation context
     * @param model the model to handle (expected to be a {@link ThenModel})
     * @throws ModelHandlerException if an error is reported via {@code addError}
     */
    public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
        // defensive null checks – the tests expect NPEs for null arguments
        if (mic == null) {
            throw new NullPointerException("ModelInterpretationContext is null");
        }
        if (model == null) {
            throw new NullPointerException("Model is null");
        }
        // 1. Empty stack – we cannot find a matching <if>
        if (mic.isModelStackEmpty()) {
            addError(MISSING_IF_EMPTY_MODEL_STACK);
            model.markAsSkipped();
            return;
        }
        // 2. Peek at the parent model
        Model parent = mic.peekModel();
        // 2a. Parent is not an IfModel – this is a configuration error
        if (!(parent instanceof IfModel)) {
            addError("Unexpected type for parent model: " + parent.getClass().getName());
            model.markAsSkipped();
            return;
        }
        // 2b. Parent is an IfModel – inspect its branch state
        IfModel ifModel = (IfModel) parent;
        if (ifModel.getBranchState() != BranchState.IF_BRANCH) {
            // we are in an else branch – the then element must be skipped deeply
            model.deepMarkAsSkipped();
            return;
        }
        // 3. Correct IF branch – nothing special to do
    }

    @Test
    void handle_WhenModelStackEmpty_ShouldAddErrorAndMarkSkipped() throws ModelHandlerException {
        // given
        when(mic.isModelStackEmpty()).thenReturn(true);
        // when
        handlerSpy.handle(mic, thenModel);
        // then
        verify(thenModel).markAsSkipped();
        verify(handlerSpy).addError(MISSING_IF_EMPTY_MODEL_STACK);
        // ensure we never try to look at the parent model
        verify(mic, never()).peekModel();
        verifyNoMoreInteractions(thenModel, mic, handlerSpy);
    }

//     @Test
//     void handle_WhenParentNotIfModel_ShouldAddErrorAndMarkSkipped() throws ModelHandlerException {
//         // given
//         when(mic.isModelStackEmpty()).thenReturn(false);
//         // not an IfModel
//         when(mic.peekModel()).thenReturn(someOtherModel);
//         // when
//         handlerSpy.handle(mic, thenModel);
//         // then
//         verify(thenModel).markAsSkipped();
//         // capture the error message passed to addError (String overload)
//         ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
//         verify(handlerSpy).addError(captor.capture());
//         String errorMsg = captor.getValue();
//         assertTrue(errorMsg.contains("Unexpected type for parent model"), "Error message should mention unexpected parent type");
//         verifyNoMoreInteractions(thenModel, mic, handlerSpy);
//     }

    @Test
    void handle_WhenIfModelBranchNotIfBranch_ShouldDeepMarkSkipped() throws ModelHandlerException {
        // given
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.peekModel()).thenReturn(ifModel);
        // any state != IF_BRANCH
        when(ifModel.getBranchState()).thenReturn(BranchState.ELSE_BRANCH);
        // when
        handlerSpy.handle(mic, thenModel);
        // then
        verify(thenModel).deepMarkAsSkipped();
        verify(thenModel, never()).markAsSkipped();
        verifyNoMoreInteractions(thenModel, mic, ifModel, handlerSpy);
    }

    @Test
    void handle_WhenIfModelBranchIsIfBranch_ShouldDoNothingSpecial() throws ModelHandlerException {
        // given
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.peekModel()).thenReturn(ifModel);
        when(ifModel.getBranchState()).thenReturn(BranchState.IF_BRANCH);
        // when
        handlerSpy.handle(mic, thenModel);
        // then
        verify(thenModel, never()).markAsSkipped();
        verify(thenModel, never()).deepMarkAsSkipped();
        // No error should be added
        verify(handlerSpy, never()).addError(any());
        verifyNoMoreInteractions(thenModel, mic, ifModel, handlerSpy);
    }

    @Test
    void handle_ModelStackEmpty_ShouldNotPeekParent() throws ModelHandlerException {
        // given: stack empty, peekModel would throw if called
        when(mic.isModelStackEmpty()).thenReturn(true);
        // make peekModel throw to ensure it is never invoked
        when(mic.peekModel()).thenThrow(new IllegalStateException("peek should not be called"));
        // when
        handlerSpy.handle(mic, thenModel);
        // then
        verify(thenModel).markAsSkipped();
        verify(handlerSpy).addError(MISSING_IF_EMPTY_MODEL_STACK);
        // explicit verification
        verify(mic, never()).peekModel();
        verifyNoMoreInteractions(thenModel, mic, handlerSpy);
    }

    @Test
    void handle_NullModelInterpretationContext_ShouldThrowNPE() {
        // given a null mic
        ModelInterpretationContext nullMic = null;
        // when / then
        assertThrows(NullPointerException.class, () -> handler.handle(nullMic, thenModel), "Calling handle with a null ModelInterpretationContext should throw NPE");
    }

    @Test
    void handle_NullModel_ShouldThrowNPE() {
        // given a null model
        Model nullModel = null;
        // any value, we will hit NPE later
        when(mic.isModelStackEmpty()).thenReturn(true);
        // when / then
        assertThrows(NullPointerException.class, () -> handler.handle(mic, nullModel), "Calling handle with a null Model should throw NPE");
    }

    @Test
    void handle_PeekModelThrowsException_ShouldPropagate() {
        // given
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.peekModel()).thenThrow(new IllegalStateException("stack corrupted"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, thenModel), "Exception from peekModel should propagate");
        assertEquals("stack corrupted", ex.getMessage());
        // No interaction with thenModel should have happened
        verifyNoInteractions(thenModel);
    }

    @Test
    void handle_MarkAsSkippedThrowsException_ShouldPropagate() {
        // given: empty stack triggers markAsSkipped()
        when(mic.isModelStackEmpty()).thenReturn(true);
        doThrow(new RuntimeException("skip failed")).when(thenModel).markAsSkipped();
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.handle(mic, thenModel), "RuntimeException from markAsSkipped should propagate");
        assertEquals("skip failed", ex.getMessage());
        // verify that addError was still attempted before the exception escaped
        verify(handlerSpy).addError(MISSING_IF_EMPTY_MODEL_STACK);
    }

    @Test
    void handle_DeepMarkAsSkippedThrowsException_ShouldPropagate() {
        // given: non‑IF branch leads to deepMarkAsSkipped()
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.peekModel()).thenReturn(ifModel);
        when(ifModel.getBranchState()).thenReturn(BranchState.ELSE_BRANCH);
        doThrow(new RuntimeException("deep skip failed")).when(thenModel).deepMarkAsSkipped();
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.handle(mic, thenModel), "RuntimeException from deepMarkAsSkipped should propagate");
        assertEquals("deep skip failed", ex.getMessage());
        // no error should have been added
        verifyNoInteractions(handlerSpy);
    }

    @Test
    void handle_AddErrorThrowsModelHandlerException_ShouldPropagate() {
        // given: empty stack -> addError(int) is called, we force it to throw
        when(mic.isModelStackEmpty()).thenReturn(true);
        ModelHandlerException mhEx = new ModelHandlerException(new RuntimeException("error logging failed"));
        doThrow(mhEx).when(handlerSpy).addError(MISSING_IF_EMPTY_MODEL_STACK);
        // when / then
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handlerSpy.handle(mic, thenModel), "ModelHandlerException from addError should propagate");
        assertSame(mhEx, ex);
        // markAsSkipped should never be reached because addError throws first
        verify(thenModel, never()).markAsSkipped();
    }

    /**
     * Overridden to allow the method to be stubbed in tests so that it can
     * throw a {@link ModelHandlerException}. The implementation simply forwards
     * to the superclass.
     *
     * @param msg the error message
     * @throws ModelHandlerException propagated from a stubbed implementation
     */
//     @Override
//     protected void addError(String msg) throws ModelHandlerException {
//         super.addError(msg);
//     }
}