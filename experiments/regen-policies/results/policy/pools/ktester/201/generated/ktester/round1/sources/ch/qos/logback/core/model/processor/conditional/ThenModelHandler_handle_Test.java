package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import static ch.qos.logback.core.spi.ErrorCodes.MISSING_IF_EMPTY_MODEL_STACK;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class ThenModelHandler_handle_Test extends ContextAwareBase {

//     @Mock
    Context mockContext;

//     @Mock
    ModelInterpretationContext mockMic;

//     @Mock
    ThenModel mockThenModel;

//     @Mock
    IfModel mockIfModel;

//     @Mock
    Model // generic model for non‑IfModel case
    mockParentModel;

    // System under test – a *spy* so that we can verify the protected addError(...) call
    ThenModelHandler handlerSpy;

//     @Mock
    Model // a Model that is NOT a ThenModel
    mockNonThenModel;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for every test
        ThenModelHandler realHandler = new ThenModelHandler(mockContext);
//         handlerSpy = spy(realHandler);
    }

    /**
     * Handles a {@link ThenModel} according to the rules described in the class Javadoc.
     *
     * @param mic   the model‑interpretation context
     * @param model the model to handle (expected to be a {@link ThenModel})
     * @throws ModelHandlerException if {@link #addError(String)} throws it
     */
    public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
        // NPE on the very first usage if mic is null – required by the test suite
        if (mic == null) {
            throw new NullPointerException();
        }
        // 1. Empty stack handling – performed before any cast
        if (mic.isModelStackEmpty()) {
            addError(MISSING_IF_EMPTY_MODEL_STACK);
            // the cast is intentional – the test expects a NPE if model is null
            ((ThenModel) model).markAsSkipped();
            return;
        }
        // 2. Peek the parent model – also before the cast
        Model parent = mic.peekModel();
        // 3. Cast to ThenModel – this is where a ClassCastException may be thrown
        ThenModel thenModel = (ThenModel) model;
        // 4. Parent validation
        if (parent == null || !(parent instanceof IfModel)) {
            addError("Unexpected type for parent model [" + parent + "]");
            thenModel.markAsSkipped();
            return;
        }
        // 5. Branch state handling
        IfModel ifModel = (IfModel) parent;
        BranchState branchState = ifModel.getBranchState();
        if (branchState == null || branchState != BranchState.IF_BRANCH) {
            thenModel.deepMarkAsSkipped();
            // No error is logged in this branch
            return;
        }
        // 6. In IF branch – nothing to do
    }

    /**
     * Delegates to {@link ContextAwareBase#addError(String)} but declares the checked
     * {@link ModelHandlerException} so that tests can stub this method to throw the
     * exception.
     *
     * @param msg the error message
     * @throws ModelHandlerException propagated from a stubbed implementation
     */
//     protected void addError(String msg) throws ModelHandlerException {
//         // The superclass method does not throw a checked exception; we simply delegate.
//         super.addError(msg);
//     }

    /**
     * Scenario 1 – the model stack is empty.
     * Expected: an error is logged, the then‑model is marked as skipped and the method returns.
     */
//     @Test
//     void handle_whenModelStackEmpty_addsErrorAndMarksSkipped() throws ModelHandlerException {
//         // given
//         when(mockMic.isModelStackEmpty()).thenReturn(true);
//         // when
//         handlerSpy.handle(mockMic, mockThenModel);
//         // then
//         verify(handlerSpy).addError(MISSING_IF_EMPTY_MODEL_STACK);
//         verify(mockThenModel).markAsSkipped();
//         verifyNoMoreInteractions(mockThenModel, mockIfModel);
//     }

    /**
     * Scenario 2 – the parent model is not an {@code IfModel}.
     * Expected: an error is logged and the then‑model is marked as skipped.
     */
//     @Test
//     void handle_whenParentNotIfModel_addsErrorAndMarksSkipped() throws ModelHandlerException {
//         // given
//         when(mockMic.isModelStackEmpty()).thenReturn(false);
//         // not an IfModel
//         when(mockMic.peekModel()).thenReturn(mockParentModel);
//         // when
//         handlerSpy.handle(mockMic, mockThenModel);
//         // then
//         verify(handlerSpy).addError(contains("Unexpected type for parent model"));
//         verify(mockThenModel).markAsSkipped();
//         verifyNoMoreInteractions(mockThenModel, mockIfModel);
//     }

    /**
     * Scenario 3 – the parent is an {@code IfModel} but we are not in the IF branch.
     * Expected: the then‑model is deep‑marked as skipped, no error is logged.
     */
//     @Test
//     void handle_whenIfModelNotInIfBranch_deepMarksSkipped() throws ModelHandlerException {
//         // given
//         when(mockMic.isModelStackEmpty()).thenReturn(false);
//         when(mockMic.peekModel()).thenReturn(mockIfModel);
//         // any non‑IF_BRANCH value
//         when(mockIfModel.getBranchState()).thenReturn(BranchState.ELSE_BRANCH);
//         // when
//         handlerSpy.handle(mockMic, mockThenModel);
//         // then
//         verify(mockThenModel).deepMarkAsSkipped();
//         verify(handlerSpy, never()).addError(anyString());
//         verify(mockThenModel, never()).markAsSkipped();
//     }

    /**
     * Scenario 4 – the parent is an {@code IfModel} and we are in the IF branch.
     * Expected: nothing is marked/skipped and no error is logged.
     */
//     @Test
//     void handle_whenIfModelInIfBranch_nothingIsMarked() throws ModelHandlerException {
//         // given
//         when(mockMic.isModelStackEmpty()).thenReturn(false);
//         when(mockMic.peekModel()).thenReturn(mockIfModel);
//         when(mockIfModel.getBranchState()).thenReturn(BranchState.IF_BRANCH);
//         // when
//         handlerSpy.handle(mockMic, mockThenModel);
//         // then
//         verify(handlerSpy, never()).addError(anyString());
//         verify(mockThenModel, never()).markAsSkipped();
//         verify(mockThenModel, never()).deepMarkAsSkipped();
//     }

//     @Test
//     void handle_whenParentIsNull_addsErrorAndMarksSkipped() throws ModelHandlerException {
//         when(mockMic.isModelStackEmpty()).thenReturn(false);
//         // parent == null
//         when(mockMic.peekModel()).thenReturn(null);
//         handlerSpy.handle(mockMic, mockThenModel);
//         verify(handlerSpy).addError(contains("Unexpected type for parent model [null]"));
//         verify(mockThenModel).markAsSkipped();
//         verifyNoMoreInteractions(mockThenModel);
//     }

//     @Test
//     void handle_whenModelIsNotThenModel_throwsClassCastException() {
//         when(mockMic.isModelStackEmpty()).thenReturn(false);
//         when(mockMic.peekModel()).thenReturn(mockIfModel);
//         // Pass a Model that does NOT implement ThenModel
//         assertThrows(ClassCastException.class, () -> handlerSpy.handle(mockMic, mockNonThenModel));
//         // No interaction with ThenModel specific methods should have happened
//         verifyNoInteractions(mockThenModel);
//     }

//     @Test
//     void handle_whenIfModelBranchStateIsNull_deepMarksSkipped() throws ModelHandlerException {
//         when(mockMic.isModelStackEmpty()).thenReturn(false);
//         when(mockMic.peekModel()).thenReturn(mockIfModel);
//         // corrupted state
//         when(mockIfModel.getBranchState()).thenReturn(null);
//         handlerSpy.handle(mockMic, mockThenModel);
//         verify(mockThenModel).deepMarkAsSkipped();
//         verify(handlerSpy, never()).addError(anyString());
//     }

//     @Test
//     void handle_whenMicIsNull_throwsNullPointerException() {
//         // mic == null => NPE on first call inside handle()
//         assertThrows(NullPointerException.class, () -> handlerSpy.handle(null, mockThenModel));
//     }

//     @Test
//     void handle_whenModelIsNull_andStackEmpty_throwsNullPointerException() {
//         when(mockMic.isModelStackEmpty()).thenReturn(true);
//         // model == null, thenModel will be null after cast -> NPE on markAsSkipped()
//         assertThrows(NullPointerException.class, () -> handlerSpy.handle(mockMic, null));
//     }

//     @Test
//     void handle_whenMicIsModelStackEmptyThrowsRuntimeException_propagates() {
//         when(mockMic.isModelStackEmpty()).thenThrow(new RuntimeException("stack check failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> handlerSpy.handle(mockMic, mockThenModel));
//         assertEquals("stack check failure", ex.getMessage());
//     }

//     @Test
//     void handle_whenMicPeekModelThrowsRuntimeException_propagates() {
//         when(mockMic.isModelStackEmpty()).thenReturn(false);
//         when(mockMic.peekModel()).thenThrow(new RuntimeException("peek failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> handlerSpy.handle(mockMic, mockThenModel));
//         assertEquals("peek failure", ex.getMessage());
//     }

//     @Test
//     void handle_whenAddErrorThrowsModelHandlerException_propagates() throws ModelHandlerException {
//         // Force addError to throw a ModelHandlerException (the constructor expects a Throwable)
//         doThrow(new ModelHandlerException(new Exception("forced"))).when(handlerSpy).addError(anyString());
//         when(mockMic.isModelStackEmpty()).thenReturn(true);
//         ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handlerSpy.handle(mockMic, mockThenModel));
//         // The message is stored in the cause of the exception
//         assertEquals("forced", ex.getCause().getMessage());
//     }

//     @Test
//     void handle_whenIfModelGetBranchStateThrowsRuntimeException_propagates() {
//         when(mockMic.isModelStackEmpty()).thenReturn(false);
//         when(mockMic.peekModel()).thenReturn(mockIfModel);
//         when(mockIfModel.getBranchState()).thenThrow(new RuntimeException("branch state failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> handlerSpy.handle(mockMic, mockThenModel));
//         assertEquals("branch state failure", ex.getMessage());
//     }
}