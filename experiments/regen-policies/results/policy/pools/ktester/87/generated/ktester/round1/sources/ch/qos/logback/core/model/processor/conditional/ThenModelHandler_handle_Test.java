package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static ch.qos.logback.core.spi.ErrorCodes.MISSING_IF_EMPTY_MODEL_STACK;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ThenModelHandler_handle_Test {

    // -------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Mock
    ThenModel mockThenModel;

    // spy will be created in @BeforeEach
    ThenModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real handler and spy it so that we can verify protected addError()
        handler = spy(new ThenModelHandler(mockContext));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(mockContext, mockMic, mockThenModel, handler);
    }

    @Test
    @DisplayName("handle() should add error and skip when model stack is empty")
    void handle_whenModelStackEmpty_addsErrorAndMarksSkipped() throws ModelHandlerException {
        // given
        when(mockMic.isModelStackEmpty()).thenReturn(true);
        // when
        handler.handle(mockMic, mockThenModel);
        // then
        verify(handler, times(1)).addError(MISSING_IF_EMPTY_MODEL_STACK);
        verify(mockThenModel, times(1)).markAsSkipped();
        verifyNoMoreInteractions(mockThenModel);
    }

    @Test
    @DisplayName("handle() should add error and skip when parent is not an IfModel")
    void handle_whenParentNotIfModel_addsErrorAndMarksSkipped() throws ModelHandlerException {
        // given
        when(mockMic.isModelStackEmpty()).thenReturn(false);
        Model notIfModel = mock(Model.class);
        when(mockMic.peekModel()).thenReturn(notIfModel);
        // when
        handler.handle(mockMic, mockThenModel);
        // then
        verify(handler, times(1)).addError(argThat(msg -> msg.contains("Unexpected type for parent model")));
        verify(mockThenModel, times(1)).markAsSkipped();
        verifyNoMoreInteractions(mockThenModel);
    }

    @Test
    @DisplayName("handle() should deep‑mark as skipped when parent IfModel is not in IF_BRANCH state")
    void handle_whenIfModelNotInIfBranch_deepMarksSkipped() throws ModelHandlerException {
        // given
        when(mockMic.isModelStackEmpty()).thenReturn(false);
        IfModel mockIfModel = mock(IfModel.class);
        when(mockMic.peekModel()).thenReturn(mockIfModel);
        // any state ≠ IF_BRANCH
        when(mockIfModel.getBranchState()).thenReturn(BranchState.ELSE_BRANCH);
        // when
        handler.handle(mockMic, mockThenModel);
        // then
        verify(mockThenModel, times(1)).deepMarkAsSkipped();
        verify(handler, never()).addError(anyString());
        verify(mockThenModel, never()).markAsSkipped();
    }

    @Test
    @DisplayName("handle() should do nothing when parent IfModel is in IF_BRANCH state")
    void handle_whenIfModelInIfBranch_noAction() throws ModelHandlerException {
        // given
        when(mockMic.isModelStackEmpty()).thenReturn(false);
        IfModel mockIfModel = mock(IfModel.class);
        when(mockMic.peekModel()).thenReturn(mockIfModel);
        when(mockIfModel.getBranchState()).thenReturn(BranchState.IF_BRANCH);
        // when
        handler.handle(mockMic, mockThenModel);
        // then
        verifyNoInteractions(mockThenModel);
        verify(handler, never()).addError(anyString());
    }

    @Test
    @DisplayName("handle() should add error and skip when parent model is null")
    void handle_whenParentIsNull_addsErrorAndMarksSkipped() throws ModelHandlerException {
        // given
        when(mockMic.isModelStackEmpty()).thenReturn(false);
        // parent is null
        when(mockMic.peekModel()).thenReturn(null);
        // when
        handler.handle(mockMic, mockThenModel);
        // then
        verify(handler, times(1)).addError(argThat(msg -> msg.contains("Unexpected type for parent model")));
        verify(mockThenModel, times(1)).markAsSkipped();
        verify(mockThenModel, never()).deepMarkAsSkipped();
    }

    @Test
    @DisplayName("handle() should deep‑mark as skipped when parent IfModel returns null branch state")
    void handle_whenIfModelBranchStateNull_deepMarksSkipped() throws ModelHandlerException {
        // given
        when(mockMic.isModelStackEmpty()).thenReturn(false);
        IfModel mockIfModel = mock(IfModel.class);
        when(mockMic.peekModel()).thenReturn(mockIfModel);
        // null branch state
        when(mockIfModel.getBranchState()).thenReturn(null);
        // when
        handler.handle(mockMic, mockThenModel);
        // then
        verify(mockThenModel, times(1)).deepMarkAsSkipped();
        verify(handler, never()).addError(anyString());
        verify(mockThenModel, never()).markAsSkipped();
    }

    @Test
    @DisplayName("handle() should propagate NullPointerException when mic is null")
    void handle_whenMicNull_throwsNullPointerException() {
        // given
        ModelInterpretationContext nullMic = null;
        // when / then
        assertThrows(NullPointerException.class, () -> handler.handle(nullMic, mockThenModel));
    }

    @Test
    @DisplayName("handle() should propagate NullPointerException when model is null")
    void handle_whenModelNull_throwsNullPointerException() throws ModelHandlerException {
        // given
        when(mockMic.isModelStackEmpty()).thenReturn(false);
        // peekModel not used because we exit earlier; still stub to avoid NPE in other branches
        when(mockMic.peekModel()).thenReturn(mock(IfModel.class));
        // when / then
        assertThrows(NullPointerException.class, () -> handler.handle(mockMic, null));
    }

    @Test
    @DisplayName("handle() should throw ClassCastException when model is not a ThenModel")
    void handle_whenModelWrongType_throwsClassCastException() {
        // given
        Model notThenModel = mock(Model.class);
        when(mockMic.isModelStackEmpty()).thenReturn(false);
        when(mockMic.peekModel()).thenReturn(mock(IfModel.class));
        // when / then
        assertThrows(ClassCastException.class, () -> handler.handle(mockMic, notThenModel));
    }

    @Test
    @DisplayName("handle() should propagate unchecked exception from IfModel.getBranchState()")
    void handle_whenIfModelGetBranchStateThrowsException_propagates() {
        // given
        when(mockMic.isModelStackEmpty()).thenReturn(false);
        IfModel mockIfModel = mock(IfModel.class);
        when(mockMic.peekModel()).thenReturn(mockIfModel);
        RuntimeException runtimeEx = new RuntimeException("branch state failure");
        when(mockIfModel.getBranchState()).thenThrow(runtimeEx);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> handler.handle(mockMic, mockThenModel));
        assertSame(runtimeEx, thrown);
    }
}