package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppenderRefModelHandler_handle_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockInterpContext;

    @Mock
    AppenderRefModel mockModel;

    @Mock
    AppenderAttachable<Object> mockAppenderAttachable;

    // the handler under test – created as a spy so we can verify protected calls
    AppenderRefModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test
        handler = spy(new AppenderRefModelHandler(mockContext));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        clearInvocations(mockContext, mockInterpContext, mockModel, mockAppenderAttachable, handler);
    }

    @Test
    void handle_WhenTopOfStackIsNotAppenderAttachable_ShouldSetErrorAndAddErrorMessage() throws Exception {
        // GIVEN – the execution stack does NOT contain an AppenderAttachable
        when(mockInterpContext.peekObject()).thenReturn(new Object());
        when(mockModel.idString()).thenReturn("testModelId");
        // WHEN
        handler.handle(mockInterpContext, mockModel);
        // THEN – the handler records an error and logs an appropriate message
        assertTrue(handler.inError, "Handler should be in error state");
        verify(handler).addError(contains("testModelId"));
        // attachRefencedAppenders must NOT be invoked
        verify(handler, never()).attachRefencedAppenders(any(), any(), any());
    }

    @Test
    void handle_WhenTopOfStackIsAppenderAttachable_ShouldDelegateAttachment() throws Exception {
        // GIVEN – a proper AppenderAttachable on the stack
        when(mockInterpContext.peekObject()).thenReturn(mockAppenderAttachable);
        // Stub the protected method so the real implementation is not executed
        doNothing().when(handler).attachRefencedAppenders(mockInterpContext, mockModel, mockAppenderAttachable);
        // WHEN
        handler.handle(mockInterpContext, mockModel);
        // THEN – the handler delegates to attachRefencedAppenders and does NOT set error flag
        assertFalse(handler.inError, "Handler should not be in error state");
        verify(handler).attachRefencedAppenders(mockInterpContext, mockModel, mockAppenderAttachable);
        // No error should be added
        verify(handler, never()).addError(anyString());
    }

    @Test
    void handle_WhenModelIsNotAppenderRefModel_ShouldThrowClassCastException() {
        // GIVEN – a proper AppenderAttachable but a model that is NOT an AppenderRefModel
        when(mockInterpContext.peekObject()).thenReturn(mockAppenderAttachable);
        // plain Model, not AppenderRefModel
        Model notAppenderRefModel = mock(Model.class);
        // WHEN / THEN – casting inside handle should throw ClassCastException
        assertThrows(ClassCastException.class, () -> handler.handle(mockInterpContext, notAppenderRefModel));
        // The handler must not have set the error flag nor called attachRefencedAppenders
        assertFalse(handler.inError, "Error flag should remain false");
        verify(handler, never()).attachRefencedAppenders(any(), any(), any());
    }

    @Test
    void handle_WhenTopOfStackIsNull_ShouldSetErrorAndNotInvokeAttachment() throws Exception {
        // GIVEN – peekObject returns null
        when(mockInterpContext.peekObject()).thenReturn(null);
        when(mockModel.idString()).thenReturn("nullTopModel");
        // WHEN
        handler.handle(mockInterpContext, mockModel);
        // THEN – behaves like the non‑AppenderAttachable case
        assertTrue(handler.inError, "Handler should be in error state");
        verify(handler).addError(contains("nullTopModel"));
        verify(handler, never()).attachRefencedAppenders(any(), any(), any());
    }

    @Test
    void handle_WhenInterpContextIsNull_ShouldThrowNullPointerException() {
        // GIVEN – null interpContext
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.handle(null, mockModel));
        // No interaction with the handler's internal state should have occurred
        assertFalse(handler.inError, "Error flag should stay false when NPE occurs early");
    }

    @Test
    void handle_WhenModelIsNull_ShouldPropagateNullPointerExceptionFromAttachment() throws Exception {
        // GIVEN – a proper AppenderAttachable but null model
        when(mockInterpContext.peekObject()).thenReturn(mockAppenderAttachable);
        // Stub attachRefencedAppenders to throw NPE when the model argument is null
        doThrow(new NullPointerException("model is null")).when(handler).attachRefencedAppenders(eq(mockInterpContext), isNull(), eq(mockAppenderAttachable));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.handle(mockInterpContext, null));
        // The handler should not have set its own error flag because the exception propagates
        assertFalse(handler.inError, "Error flag should remain false when NPE propagates");
    }

    @Test
    void handle_WhenAttachRefencedAppendersThrowsModelHandlerException_ShouldPropagateIt() throws Exception {
        // GIVEN – proper stack and model, but the delegated method throws ModelHandlerException
        when(mockInterpContext.peekObject()).thenReturn(mockAppenderAttachable);
        ModelHandlerException mhe = new ModelHandlerException(new Exception("delegated failure"));
        doThrow(mhe).when(handler).attachRefencedAppenders(mockInterpContext, mockModel, mockAppenderAttachable);
        // WHEN / THEN
        ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mockInterpContext, mockModel));
        assertSame(mhe, thrown, "The same exception instance should be propagated");
        // No error flag should be set by the handler itself
        assertFalse(handler.inError, "Handler should not set inError when exception propagates");
    }

    @Test
    void handle_WhenAttachRefencedAppendersThrowsRuntimeException_ShouldPropagateIt() throws Exception {
        // GIVEN – proper stack and model, but the delegated method throws an unchecked exception
        when(mockInterpContext.peekObject()).thenReturn(mockAppenderAttachable);
        IllegalStateException ise = new IllegalStateException("runtime failure");
        doThrow(ise).when(handler).attachRefencedAppenders(mockInterpContext, mockModel, mockAppenderAttachable);
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> handler.handle(mockInterpContext, mockModel));
        assertSame(ise, thrown, "The same runtime exception should be propagated");
        // The handler must not have set its own error flag
        assertFalse(handler.inError, "Handler should not set inError when unchecked exception propagates");
    }
}
