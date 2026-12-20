package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.jupiter.api.*;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.conditional.IfModel;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IfModelHandler_postHandle_Test {

    // Shared test fixtures
    private Context mockContext;

    private IfModelHandler realHandler;

    // spy
    private IfModelHandler handler;

    private ModelInterpretationContext mic;

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Mock the Context – the handler does not use it in postHandle
        mockContext = mock(Context.class);
        // Real instance of the class under test
        realHandler = new IfModelHandler(mockContext);
        // Spy so we can verify protected addError/addWarn calls
        handler = spy(realHandler);
        // Mocked Mic and Model – only the Mic behaviour matters for postHandle
        mic = mock(ModelInterpretationContext.class);
        model = mock(Model.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockContext, mic, model, handler);
        // Ensure clean state for the next test.
        reset(mockContext, mic, model, handler);
    }

    // Helper to configure the scenario where the top of the stack is NOT the expected IfModel
    private void WhenTopNotIfModelSetup() {
        // Prepare a distinct Model that is NOT the IfModel stored in the handler
        Model unexpected = mock(Model.class);
        // Set a dummy IfModel on the handler (any instance will do)
        IfModel dummyIfModel = mock(IfModel.class);
        handler.ifModel = dummyIfModel;
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.peekModel()).thenReturn(unexpected);
    }

    /**
     * Configures a scenario where the object on top of the model stack is
     * *not* the {@code IfModel} stored inside the handler.
     */
    private void whenTopNotIfModelSetup() {
        // Distinct unexpected Model
        Model unexpected = mock(Model.class);
        // Dummy IfModel stored in the handler (any instance)
        IfModel dummyIfModel = mock(IfModel.class);
        handler.ifModel = dummyIfModel;
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.peekModel()).thenReturn(unexpected);
    }

    @Test
    void testPostHandleWhenModelStackEmpty() throws ModelHandlerException {
        // GIVEN
        when(mic.isModelStackEmpty()).thenReturn(true);
        // WHEN
        handler.postHandle(mic, model);
        // THEN
        verify(handler).addError("Unexpected unexpected empty model stack.");
        // No further interactions with Mic
        verifyNoMoreInteractions(mic);
    }

    @Test
    void testPostHandleWhenTopNotIfModel() throws ModelHandlerException {
        // GIVEN
        WhenTopNotIfModelSetup();
        // WHEN
        handler.postHandle(mic, model);
        // THEN
        // Expect a warning that mentions both the unexpected object and the expected IfModel
        verify(handler).addWarn(contains("The object ["));
        verify(handler).addWarn(contains("] on the top the of the stack is not the expected ["));
        // popModel must NOT be called
        verify(mic, never()).popModel();
    }

    @Test
    void testPostHandleWhenTopIsIfModel() throws ModelHandlerException {
        // GIVEN
        IfModel ifModel = mock(IfModel.class);
        // expose the package‑private field directly (same package)
        handler.ifModel = ifModel;
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.peekModel()).thenReturn(ifModel);
        // popModel does nothing – just stub it to return null (popModel returns a Model)
        when(mic.popModel()).thenReturn(null);
        // WHEN
        handler.postHandle(mic, model);
        // THEN
        // No error or warning should be emitted
        verify(handler, never()).addError(anyString());
        verify(handler, never()).addWarn(anyString());
        // popModel must be invoked exactly once
        verify(mic, times(1)).popModel();
    }

    @Test
    void testPostHandleIfModelNullAndStackTopNull() throws ModelHandlerException {
        // GIVEN: both handler.ifModel and mic.peekModel() are null
        handler.ifModel = null;
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.peekModel()).thenReturn(null);
        // popModel returns null (no exception)
        when(mic.popModel()).thenReturn(null);
        // WHEN
        handler.postHandle(mic, model);
        // THEN: treat as matching, pop once, no logging
        verify(handler, never()).addError(anyString());
        verify(handler, never()).addWarn(anyString());
        verify(mic, times(1)).popModel();
    }

    @Test
    void testPostHandleIfModelNullAndStackTopDifferentObject() throws ModelHandlerException {
        // GIVEN: handler.ifModel is null, but stack top is a non‑null object
        handler.ifModel = null;
        Model unexpected = mock(Model.class);
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.peekModel()).thenReturn(unexpected);
        // WHEN
        handler.postHandle(mic, model);
        // THEN: warning emitted, popModel NOT called
        verify(handler).addWarn(argThat(s -> s.contains("The object [") && s.contains(unexpected.toString())));
        verify(mic, never()).popModel();
    }

    @Test
    void testPostHandleIfModelNonNullAndStackTopNull() throws ModelHandlerException {
        // GIVEN: handler.ifModel is a real IfModel, stack top is null
        IfModel storedIfModel = mock(IfModel.class);
        handler.ifModel = storedIfModel;
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.peekModel()).thenReturn(null);
        // WHEN
        handler.postHandle(mic, model);
        // THEN: warning about "null" and no pop
        verify(handler).addWarn(argThat(s -> s.contains("The object [null]")));
        verify(mic, never()).popModel();
    }

    @Test
    void testPostHandlePopModelThrowsRuntimeException() {
        // GIVEN: matching IfModel but popModel throws
        IfModel ifModel = mock(IfModel.class);
        handler.ifModel = ifModel;
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.peekModel()).thenReturn(ifModel);
        doThrow(new IllegalStateException("pop failed")).when(mic).popModel();
        // WHEN / THEN: exception propagates, no error/warn logged before the throw
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.postHandle(mic, model));
        assertEquals("pop failed", ex.getMessage());
        verify(handler, never()).addError(anyString());
        verify(handler, never()).addWarn(anyString());
    }

    @Test
    void testPostHandleMicIsNull() {
        // GIVEN: mic is null
        // WHEN / THEN: NullPointerException is thrown when dereferencing mic
        assertThrows(NullPointerException.class, () -> handler.postHandle(null, model));
    }
}
