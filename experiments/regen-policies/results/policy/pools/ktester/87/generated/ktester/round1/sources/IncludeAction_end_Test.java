package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.model.IncludeModel;

@ExtendWith(MockitoExtension.class)
class IncludeAction_end_Test {

    /**
     * The action under test – we use a *spy* so that we can verify protected
     *  calls such as {@code addWarn}.
     */
    private IncludeAction actionSpy;

    /**
     * Mocks for the models that the action manipulates.
     */
    @Mock
    private Model parentModelMock;

    @Mock
    private Model includeModelMock;

    @Mock
    private Model otherModelMock;

    /**
     * Mocked interpretation context used to control the stack behaviour.
     */
    @Mock
    private SaxEventInterpretationContext seicMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real IncludeAction and wrap it with a spy so that we can
        // verify calls to the protected addWarn method.
        IncludeAction realAction = new IncludeAction();
        actionSpy = spy(realAction);
        // Wire the package‑private fields directly (test class is in the same package).
        actionSpy.parentModel = parentModelMock;
//         actionSpy.includeModel = includeModelMock;
        // default for most tests
        actionSpy.inError = false;
        // Common stubbing for the include model.
        when(includeModelMock.idString()).thenReturn("includeModel");
        // By default the context returns the correct model on the top of the stack.
        when(seicMock.peekModel()).thenReturn(includeModelMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(parentModelMock, includeModelMock, otherModelMock, seicMock);
    }

    @Test
    void end_ShouldReturnImmediatelyWhenInErrorIsTrue() throws ActionException {
        // Arrange
        actionSpy.inError = true;
        // Act
        actionSpy.end(seicMock, "include");
        // Assert
        // No interaction with the context or models and no warning emitted.
        verifyNoInteractions(seicMock, parentModelMock, includeModelMock);
        verify(actionSpy, never()).addWarn(anyString());
    }

    @Test
    void end_ShouldWarnWhenTopOfStackIsNotIncludeModel() throws ActionException {
        // Arrange
        // Simulate a different model being on top of the stack.
        when(seicMock.peekModel()).thenReturn(otherModelMock);
        // Ensure there is no parent model to avoid pop/addSubModel side‑effects.
        actionSpy.parentModel = null;
        // Act
        actionSpy.end(seicMock, "include");
        // Assert
        // Two warnings are expected (the code adds two separate warnings).
        verify(actionSpy, times(2)).addWarn(anyString());
        // No interaction with parent or pop when parentModel is null.
        verify(seicMock, never()).popModel();
        verify(parentModelMock, never()).addSubModel(any());
    }

    @Test
    void end_ShouldAddSubModelAndPopWhenParentExistsAndTopIsIncludeModel() throws ActionException {
        // Arrange
        // parentModelMock is already set in setupBeforeEach.
        // The context already returns includeModelMock as the top of the stack.
        // Act
        actionSpy.end(seicMock, "include");
        // Assert
        // The parent should receive the include model as a sub‑model.
        verify(parentModelMock, times(1)).addSubModel(includeModelMock);
        // The context should pop the model.
        verify(seicMock, times(1)).popModel();
        // No warnings should be emitted in the successful path.
        verify(actionSpy, never()).addWarn(anyString());
    }

    @Test
    void end_ShouldThrowNPEWhenIncludeModelIsNullAndStackTopDiffers() {
        // Arrange
        // includeModel is null
        actionSpy.includeModel = null;
        // top is non‑null
        when(seicMock.peekModel()).thenReturn(otherModelMock);
        // parent is irrelevant for this path
        actionSpy.parentModel = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> actionSpy.end(seicMock, "include"));
        // No warnings should be emitted because the NPE occurs before addWarn.
        verify(actionSpy, never()).addWarn(anyString());
    }

    @Test
    void end_ShouldCompleteSilentlyWhenBothIncludeModelAndStackTopAreNull() throws ActionException {
        // Arrange
        actionSpy.includeModel = null;
        when(seicMock.peekModel()).thenReturn(null);
        actionSpy.parentModel = null;
        // Act
        actionSpy.end(seicMock, "include");
        // Assert
        verify(actionSpy, never()).addWarn(anyString());
        verify(seicMock, never()).popModel();
        verify(parentModelMock, never()).addSubModel(any());
    }

    @Test
    void end_WarningMessageShouldContainIncludeModelIdString() throws ActionException {
        // Arrange
        when(includeModelMock.idString()).thenReturn("my-include-id");
        when(seicMock.peekModel()).thenReturn(otherModelMock);
        actionSpy.parentModel = null;
        // Capture warning messages
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        // Act
        actionSpy.end(seicMock, "include");
        // Assert
        verify(actionSpy, times(2)).addWarn(captor.capture());
        List<String> warnings = captor.getAllValues();
        assertTrue(warnings.get(0).contains("my-include-id"), "First warning should contain includeModel.idString()");
    }

    @Test
    void end_ShouldThrowNPEWhenInterpretationContextIsNull() {
        // Arrange
        actionSpy.inError = false;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> actionSpy.end(null, "include"));
    }

    @Test
    void end_ShouldThrowNPEWhenIncludeModelIsNullEvenIfParentExists() {
        // Arrange
        actionSpy.includeModel = null;
        actionSpy.parentModel = parentModelMock;
        // non‑null top
        when(seicMock.peekModel()).thenReturn(otherModelMock);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> actionSpy.end(seicMock, "include"));
        // Verify that parentModel.addSubModel was never called because we failed earlier.
        verify(parentModelMock, never()).addSubModel(any());
    }

    @Test
    void end_ShouldLogWarningsAndStillHandleParentWhenStackTopDiffers() throws ActionException {
        // Arrange
        // different model
        when(seicMock.peekModel()).thenReturn(otherModelMock);
        // parentModelMock already set in @BeforeEach
        // Act
        actionSpy.end(seicMock, "include");
        // Assert
        verify(actionSpy, times(2)).addWarn(anyString());
        verify(parentModelMock, times(1)).addSubModel(includeModelMock);
        verify(seicMock, times(1)).popModel();
    }

    @Test
    void end_ShouldPropagateExceptionFromParentAddSubModel() {
        // Arrange
        doThrow(new IllegalStateException("addSubModel failed")).when(parentModelMock).addSubModel(includeModelMock);
        // Ensure stack top matches includeModel to reach the addSubModel call.
        when(seicMock.peekModel()).thenReturn(includeModelMock);
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> actionSpy.end(seicMock, "include"));
        assertEquals("addSubModel failed", ex.getMessage());
        // popModel should never be invoked because exception occurs first.
        verify(seicMock, never()).popModel();
    }

    @Test
    void end_ShouldPropagateExceptionFromPopModel() {
        // Arrange
        when(seicMock.peekModel()).thenReturn(includeModelMock);
        doThrow(new IllegalStateException("popModel failed")).when(seicMock).popModel();
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> actionSpy.end(seicMock, "include"));
        assertEquals("popModel failed", ex.getMessage());
        // addSubModel should have been called before the exception.
        verify(parentModelMock, times(1)).addSubModel(includeModelMock);
    }

    @Test
    void end_ShouldPropagateRuntimeExceptionFromIncludeModelIdString() {
        // Arrange
        when(includeModelMock.idString()).thenThrow(new IllegalStateException("idString failed"));
        // force warning path
        when(seicMock.peekModel()).thenReturn(otherModelMock);
        actionSpy.parentModel = null;
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> actionSpy.end(seicMock, "include"));
        assertEquals("idString failed", ex.getMessage());
        // No further interactions after the exception.
        verify(actionSpy, never()).addWarn(anyString());
    }
}