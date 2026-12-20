package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ElseModelHandler_handle_Test {

    // Class under test
    private ElseModelHandler handler;

    // Mocks
    @Mock
    private Context mockContext;

    @Mock
    private ModelInterpretationContext mic;

    @Mock
    private ElseModel elseModel;

    @Mock
    private IfModel ifModel;

    @Mock
    private Model // a model that is NOT an IfModel
    otherModel;

    // Helper subclass to test that a subclass of IfModel is still recognised as an IfModel
    static class CustomIfModel extends IfModel {

        // Minimal concrete subclass – no extra behaviour needed for the test
        public CustomIfModel() {
            // IfModel has a no‑arg constructor, so we just use the default super()
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test
        handler = new ElseModelHandler(mockContext);
    }

    /**
     * Scenario 1:
     * The parent model on the MIC stack is NOT an {@link IfModel}.
     * Expected behaviour:
     *   - {@link ElseModel#markAsSkipped()} is invoked.
     *   - The method returns without throwing.
     */
    @Test
    void handle_parentNotIfModel_marksElseSkipped() throws ModelHandlerException {
        // GIVEN
        // parent is not an IfModel
        when(mic.peekModel()).thenReturn(otherModel);
        // WHEN
        handler.handle(mic, elseModel);
        // THEN
        verify(elseModel, times(1)).markAsSkipped();
        // No deepMarkAsSkipped should be called
        verify(elseModel, never()).deepMarkAsSkipped();
    }

    /**
     * Scenario 2:
     * The parent model is an {@link IfModel} whose branch state is ELSE_BRANCH.
     * Expected behaviour:
     *   - Neither {@code markAsSkipped()} nor {@code deepMarkAsSkipped()} is invoked.
     */
    @Test
    void handle_parentIfModelElseBranch_noSkip() throws ModelHandlerException {
        // GIVEN
        when(mic.peekModel()).thenReturn(ifModel);
        when(ifModel.getBranchState()).thenReturn(BranchState.ELSE_BRANCH);
        // WHEN
        handler.handle(mic, elseModel);
        // THEN
        verify(elseModel, never()).markAsSkipped();
        verify(elseModel, never()).deepMarkAsSkipped();
    }

    /**
     * Scenario 3:
     * The parent model is an {@link IfModel} whose branch state is NOT ELSE_BRANCH.
     * Expected behaviour:
     *   - {@link ElseModel#deepMarkAsSkipped()} is invoked.
     */
    @Test
    void handle_parentIfModelNotElseBranch_deepMarksSkipped() throws ModelHandlerException {
        // GIVEN
        when(mic.peekModel()).thenReturn(ifModel);
        // Choose a branch state different from ELSE_BRANCH (e.g., IF_BRANCH)
        when(ifModel.getBranchState()).thenReturn(BranchState.IF_BRANCH);
        // WHEN
        handler.handle(mic, elseModel);
        // THEN
        verify(elseModel, times(1)).deepMarkAsSkipped();
        // markAsSkipped should NOT be called in this path
        verify(elseModel, never()).markAsSkipped();
    }

    @Test
    void handle_parentIsNull_logsErrorAndMarksSkipped() throws ModelHandlerException {
        // GIVEN
        when(mic.peekModel()).thenReturn(null);
        ElseModelHandler spyHandler = spy(handler);
        // WHEN
        spyHandler.handle(mic, elseModel);
        // THEN
        verify(spyHandler, times(1)).addError(contains("Unexpected type for parent model [null]"));
        verify(elseModel, times(1)).markAsSkipped();
        verify(elseModel, never()).deepMarkAsSkipped();
    }

    @Test
    void handle_nullMic_throwsNullPointerException() {
        // mic is null – the method should NPE before any handling logic
        assertThrows(NullPointerException.class, () -> handler.handle(null, elseModel));
    }

    @Test
    void handle_nullModel_throwsNullPointerException() {
        // model is null – the cast to ElseModel triggers NPE
        assertThrows(NullPointerException.class, () -> handler.handle(mic, null));
    }

    @Test
    void handle_wrongModelType_throwsClassCastException() {
        // Provide a Model that is NOT an ElseModel
        Model wrongModel = mock(Model.class);
        assertThrows(ClassCastException.class, () -> handler.handle(mic, wrongModel));
    }

    @Test
    void handle_peekModelThrowsRuntimeException_propagates() {
        // GIVEN
        when(mic.peekModel()).thenThrow(new IllegalStateException("peek failed"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, elseModel));
        assertEquals("peek failed", ex.getMessage());
    }

    @Test
    void handle_parentIfModelBranchStateNull_deepMarksSkipped() throws ModelHandlerException {
        // GIVEN
        when(mic.peekModel()).thenReturn(ifModel);
        // null branch state
        when(ifModel.getBranchState()).thenReturn(null);
        // WHEN
        handler.handle(mic, elseModel);
        // THEN
        verify(elseModel, times(1)).deepMarkAsSkipped();
        verify(elseModel, never()).markAsSkipped();
    }

    @Test
    void handle_subclassIfModelElseBranch_noAction() throws ModelHandlerException {
        // GIVEN
        CustomIfModel customIf = mock(CustomIfModel.class);
        when(mic.peekModel()).thenReturn(customIf);
        when(customIf.getBranchState()).thenReturn(BranchState.ELSE_BRANCH);
        // WHEN
        handler.handle(mic, elseModel);
        // THEN
        verify(elseModel, never()).markAsSkipped();
        verify(elseModel, never()).deepMarkAsSkipped();
    }

    @Test
    void handle_markAsSkippedThrowsException_propagatesAfterLogging() {
        // GIVEN
        // non‑IfModel triggers markAsSkipped
        when(mic.peekModel()).thenReturn(otherModel);
        ElseModelHandler spyHandler = spy(handler);
        doThrow(new IllegalArgumentException("skip failed")).when(elseModel).markAsSkipped();
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spyHandler.handle(mic, elseModel));
        assertEquals("skip failed", ex.getMessage());
        // Ensure the error was logged before the exception escaped
        verify(spyHandler, times(1)).addError(contains("Unexpected type for parent model"));
    }

    @Test
    void handle_deepMarkSkippedThrowsRuntimeException_propagates() {
        // GIVEN
        when(mic.peekModel()).thenReturn(ifModel);
        when(ifModel.getBranchState()).thenReturn(BranchState.IF_BRANCH);
        doThrow(new RuntimeException("deep skip failed")).when(elseModel).deepMarkAsSkipped();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.handle(mic, elseModel));
        assertEquals("deep skip failed", ex.getMessage());
    }
}
