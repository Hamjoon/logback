package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppenderRefModelHandler_handle_Test {

    private Context context;

    private AppenderRefModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // a concrete Context implementation required by the handler constructor
        context = new ContextBase();
        handler = new AppenderRefModelHandler(context);
    }

    @Test
    void handle_whenTopObjectIsNotAppenderAttachable_setsInErrorAndAddsErrorMessage() throws ModelHandlerException {
        // GIVEN
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);
        // not an AppenderAttachable
        when(mic.peekObject()).thenReturn(new Object());
        // make model.idString() return a deterministic value for the error message
        when(((Model) model).idString()).thenReturn("APP-REF-1");
        // Spy on the handler to verify the protected addError call
        AppenderRefModelHandler spyHandler = spy(handler);
        // WHEN
        spyHandler.handle(mic, model);
        // THEN
        assertTrue(spyHandler.inError, "inError flag should be true when no AppenderAttachable is on the stack");
        verify(spyHandler, times(1)).addError(argThat(msg -> msg != null && msg.contains("Could not find an AppenderAttachable") && msg.contains("APP-REF-1")));
    }

    @Test
    void handle_whenTopObjectIsAppenderAttachable_invokesAttachRefencedAppenders() throws ModelHandlerException {
        // GIVEN
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> attachable = mock(AppenderAttachable.class);
        when(mic.peekObject()).thenReturn(attachable);
        // Spy on the handler to intercept the protected attachRefencedAppenders method
        AppenderRefModelHandler spyHandler = spy(handler);
        // Prevent the real attachRefencedAppenders from executing (it may depend on other infrastructure)
        doNothing().when(spyHandler).attachRefencedAppenders(eq(mic), eq(appenderRefModel), eq(attachable));
        // WHEN
        spyHandler.handle(mic, appenderRefModel);
        // THEN
        assertFalse(spyHandler.inError, "inError flag should remain false when an AppenderAttachable is present");
        verify(spyHandler, times(1)).attachRefencedAppenders(mic, appenderRefModel, attachable);
    }

    @Test
    void handle_whenPeekObjectReturnsNull_setsInErrorAndAddsErrorMessage() throws ModelHandlerException {
        // GIVEN
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);
        // stack empty
        when(mic.peekObject()).thenReturn(null);
        when(((Model) model).idString()).thenReturn("APP-REF-3");
        AppenderRefModelHandler spyHandler = spy(handler);
        // WHEN
        spyHandler.handle(mic, model);
        // THEN
        assertTrue(spyHandler.inError, "inError should be true when peekObject() returns null");
        verify(spyHandler, times(1)).addError(argThat(msg -> msg != null && msg.contains("Could not find an AppenderAttachable") && msg.contains("APP-REF-3")));
        // attachRefencedAppenders must never be called
        verify(spyHandler, never()).attachRefencedAppenders(any(), any(), any());
    }

    @Test
    void handle_whenAttachRefencedAppendersThrowsException_propagatesIt() throws ModelHandlerException {
        // GIVEN
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> attachable = mock(AppenderAttachable.class);
        when(mic.peekObject()).thenReturn(attachable);
        AppenderRefModelHandler spyHandler = spy(handler);
        // ModelHandlerException expects a Throwable cause, not a String message.
        ModelHandlerException expected = new ModelHandlerException(new Exception("boom"));
        doThrow(expected).when(spyHandler).attachRefencedAppenders(eq(mic), eq(appenderRefModel), eq(attachable));
        // WHEN / THEN
        ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> spyHandler.handle(mic, appenderRefModel), "Exception from attachRefencedAppenders should propagate");
        assertSame(expected, thrown, "Propagated exception must be the same instance");
        assertFalse(spyHandler.inError, "inError should stay false when exception is thrown from delegate");
        verify(spyHandler, never()).addError(anyString());
    }

    @Test
    void handle_whenModelIsNotAppenderRefModel_throwsClassCastException() {
        // GIVEN
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> attachable = mock(AppenderAttachable.class);
        when(mic.peekObject()).thenReturn(attachable);
        // not an AppenderRefModel
        Model genericModel = mock(Model.class);
        AppenderRefModelHandler spyHandler = spy(handler);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> spyHandler.handle(mic, genericModel), "Casting a non‑AppenderRefModel should throw ClassCastException");
        // No error flag should be set and no error message added
        assertFalse(spyHandler.inError, "inError must remain false after ClassCastException");
        verify(spyHandler, never()).addError(anyString());
        verify(spyHandler, never()).attachRefencedAppenders(any(), any(), any());
    }

    @Test
    void handle_whenInterpretationContextIsNull_throwsNullPointerException() {
        // GIVEN
        Model model = mock(Model.class);
        when(((Model) model).idString()).thenReturn("APP-REF-NULL-CTX");
        AppenderRefModelHandler spyHandler = spy(handler);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> spyHandler.handle(null, model), "Passing a null ModelInterpretationContext should cause NPE");
        // Verify that no internal methods were called
        assertFalse(spyHandler.inError, "inError should stay false after NPE");
        verify(spyHandler, never()).addError(anyString());
        verify(spyHandler, never()).attachRefencedAppenders(any(), any(), any());
    }

    @Test
    void handle_whenModelIsNull_throwsNullPointerException() {
        // GIVEN
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> attachable = mock(AppenderAttachable.class);
        when(mic.peekObject()).thenReturn(attachable);
        AppenderRefModelHandler spyHandler = spy(handler);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> spyHandler.handle(mic, null), "Passing a null Model should cause NPE");
        // No error flag or messages should be set
        assertFalse(spyHandler.inError, "inError should stay false after NPE");
        verify(spyHandler, never()).addError(anyString());
        verify(spyHandler, never()).attachRefencedAppenders(any(), any(), any());
    }

    @Test
    void handle_whenPeekObjectThrowsRuntimeException_propagatesIt() {
        // GIVEN
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);
        when(mic.peekObject()).thenThrow(new IllegalStateException("peek failed"));
        AppenderRefModelHandler spyHandler = spy(handler);
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> spyHandler.handle(mic, model), "RuntimeException from peekObject() must propagate");
        assertEquals("peek failed", thrown.getMessage());
        // No internal state changes
        assertFalse(spyHandler.inError, "inError should stay false when peekObject throws");
        verify(spyHandler, never()).addError(anyString());
        verify(spyHandler, never()).attachRefencedAppenders(any(), any(), any());
    }
}
