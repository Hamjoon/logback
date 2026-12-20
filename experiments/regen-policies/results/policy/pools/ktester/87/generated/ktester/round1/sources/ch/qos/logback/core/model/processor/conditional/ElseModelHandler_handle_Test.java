package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ElseModelHandler_handle_Test {

    // ----- Mocks -------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Mock
    ElseModel mockElseModel;

    @Mock
    IfModel mockIfModel;

    // any Model that is NOT an IfModel
    @Mock
    Model mockNonIfParent;

    // ----- System under test -------------------------------------------------
    ElseModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test; we will spy on it to verify protected calls
        handler = spy(new ElseModelHandler(mockContext));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep tests isolated
        reset(mockContext, mockMic, mockElseModel, mockIfModel, mockNonIfParent, handler);
    }

    // ------------------------------------------------------------------------
    @Test
    void whenParentIsNotIfModel_thenErrorAddedAndModelSkipped() throws ModelHandlerException {
        // GIVEN: peekModel() returns a Model that is NOT an IfModel
        when(mockMic.peekModel()).thenReturn(mockNonIfParent);
        // WHEN
        handler.handle(mockMic, mockElseModel);
        // THEN
        // an error should be logged
        verify(handler, times(1)).addError(argThat(msg -> msg != null && msg.contains("Unexpected type for parent model")));
        // shallow skip must be invoked
        verify(mockElseModel, times(1)).markAsSkipped();
        // deep skip must NOT be invoked
        verify(mockElseModel, never()).deepMarkAsSkipped();
    }

    // ------------------------------------------------------------------------
    @Test
    void whenParentIsIfModelButNotElseBranch_thenDeepMarkAsSkipped() throws ModelHandlerException {
        // GIVEN
        when(mockMic.peekModel()).thenReturn(mockIfModel);
        // any state ≠ ELSE_BRANCH – we use null because the enum only defines ELSE_BRANCH in this code base
        when(mockIfModel.getBranchState()).thenReturn(null);
        // WHEN
        handler.handle(mockMic, mockElseModel);
        // THEN
        // No error should be added
        verify(handler, never()).addError(anyString());
        // markAsSkipped must NOT be called
        verify(mockElseModel, never()).markAsSkipped();
        // deepMarkAsSkipped must be called once
        verify(mockElseModel, times(1)).deepMarkAsSkipped();
    }

    // ------------------------------------------------------------------------
    @Test
    void whenParentIsIfModelAndElseBranch_thenNoSkipAndNoError() throws ModelHandlerException {
        // GIVEN
        when(mockMic.peekModel()).thenReturn(mockIfModel);
        when(mockIfModel.getBranchState()).thenReturn(BranchState.ELSE_BRANCH);
        // WHEN
        handler.handle(mockMic, mockElseModel);
        // THEN
        // No error should be added
        verify(handler, never()).addError(anyString());
        // Neither shallow nor deep skip should be invoked
        verify(mockElseModel, never()).markAsSkipped();
        verify(mockElseModel, never()).deepMarkAsSkipped();
    }

    // ------------------------------------------------------------------------
    @Test
    void whenParentIsNull_thenErrorAddedAndModelSkipped() throws ModelHandlerException {
        // GIVEN: peekModel() returns null
        when(mockMic.peekModel()).thenReturn(null);
        // WHEN
        handler.handle(mockMic, mockElseModel);
        // THEN
        verify(handler, times(1)).addError(argThat(msg -> msg != null && msg.contains("Unexpected type for parent model [null]")));
        verify(mockElseModel, times(1)).markAsSkipped();
        verify(mockElseModel, never()).deepMarkAsSkipped();
    }

    // ------------------------------------------------------------------------
    @Test
    void whenMicIsNull_thenThrowsNullPointerException() {
        // GIVEN: mic is null
        ModelInterpretationContext nullMic = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.handle(nullMic, mockElseModel), "Expected NPE because mic is null");
    }

    // ------------------------------------------------------------------------
    @Test
    void whenModelIsNull_thenThrowsNullPointerException() {
        // GIVEN: model argument is null
        ElseModel nullModel = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.handle(mockMic, nullModel), "Expected NPE because model is null (cast succeeds but later usage fails)");
    }

    // ------------------------------------------------------------------------
    @Test
    void whenBothMicAndModelAreNull_thenThrowsNullPointerException() {
        // GIVEN: both arguments are null
        ModelInterpretationContext nullMic = null;
        ElseModel nullModel = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.handle(nullMic, nullModel), "Expected NPE due to null mic (first failure point)");
    }
}
