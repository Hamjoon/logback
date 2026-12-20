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

    @Mock
    Context contextMock;

    @Mock
    ModelInterpretationContext micMock;

    @Mock
    ElseModel elseModelMock;

    @Mock
    IfModel ifModelMock;

    @Mock
    Model // used for the “not an IfModel” case
    genericParentMock;

    // The handler under test – we spy on it to verify protected addError calls
    ElseModelHandler handlerSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real handler instance and wrap it with a spy.
        handlerSpy = spy(new ElseModelHandler(contextMock));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        reset(contextMock, micMock, elseModelMock, ifModelMock, genericParentMock, handlerSpy);
    }

    @Test
    void handle_parentNotIfModel_marksElseModelSkipped_andAddsError() throws ModelHandlerException {
        // GIVEN
        when(micMock.peekModel()).thenReturn(genericParentMock);
        // WHEN
        handlerSpy.handle(micMock, elseModelMock);
        // THEN
        // Verify that an error was logged (protected method addError)
        verify(handlerSpy).addError(Mockito.matches("Unexpected type for parent model \\[.*\\]"));
        // Verify that the ElseModel was marked as skipped (shallow)
        verify(elseModelMock).markAsSkipped();
        // deepMarkAsSkipped must NOT be called in this branch
        verify(elseModelMock, never()).deepMarkAsSkipped();
    }

    @Test
    void handle_parentIfModelBranchNotElse_deepMarksElseModelSkipped() throws ModelHandlerException {
        // GIVEN
        when(micMock.peekModel()).thenReturn(ifModelMock);
        // Simulate a branch state that is NOT ELSE_BRANCH (e.g., null)
        when(ifModelMock.getBranchState()).thenReturn(null);
        // WHEN
        handlerSpy.handle(micMock, elseModelMock);
        // THEN
        // No error should be added because the parent type is correct
        verify(handlerSpy, never()).addError(anyString());
        // The ElseModel should be deep‑marked as skipped
        verify(elseModelMock).deepMarkAsSkipped();
        // markAsSkipped must NOT be called in this path
        verify(elseModelMock, never()).markAsSkipped();
    }

    @Test
    void handle_parentIfModelBranchIsElse_noSkippingOccurs() throws ModelHandlerException {
        // GIVEN
        when(micMock.peekModel()).thenReturn(ifModelMock);
        when(ifModelMock.getBranchState()).thenReturn(BranchState.ELSE_BRANCH);
        // WHEN
        handlerSpy.handle(micMock, elseModelMock);
        // THEN
        // No error should be added
        verify(handlerSpy, never()).addError(anyString());
        // Neither shallow nor deep skip should be invoked
        verify(elseModelMock, never()).markAsSkipped();
        verify(elseModelMock, never()).deepMarkAsSkipped();
    }

    /**
     * Scenario: the {@code ModelInterpretationContext} argument is {@code null}.
     * Expected behaviour: a {@link NullPointerException} is thrown because the method
     * dereferences {@code mic}.
     */
    @Test
    void handle_nullMic_throwsNullPointerException() {
        // GIVEN
        ModelInterpretationContext nullMic = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handlerSpy.handle(nullMic, elseModelMock), "handle() should throw NPE when mic is null");
    }
}
