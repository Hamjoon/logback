package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.ContextUtil;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ShutdownHookModelHandler_postHandle_Test {

    // shared across all tests
    static Context staticContext;

    // instance under test
    ShutdownHookModelHandler handler;

    // mock MIC
    @Mock
    ModelInterpretationContext mic;

    // mock Model (not used directly)
    @Mock
    Model model;

    // -------------------------------------------------------------------------
    @BeforeAll
    static void setupBeforeAll() {
        // a simple mock Context is enough – no special behaviour is required
        staticContext = mock(Context.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh handler for every test
        handler = new ShutdownHookModelHandler(staticContext);
        // reset the mock between tests (MockitoExtension does this automatically,
        // but we keep the explicit reset for clarity)
        reset(mic);
    }

    // -------------------------------------------------------------------------
    @Test
    void whenInErrorIsTrue_thenMethodReturnsImmediately() throws Exception {
        // arrange
        // simulate error state
        handler.inError = true;
        ShutdownHookModelHandler spyHandler = spy(handler);
        // act
        spyHandler.postHandle(mic, model);
        // assert – MIC should not be touched and no warning should be issued
        verifyNoInteractions(mic);
        verify(spyHandler, never()).addWarn(anyString());
    }

    @Test
    void whenTopObjectIsHook_thenShutdownHookIsRegisteredAndObjectPopped() throws Exception {
        // arrange
        handler.inError = false;
        ShutdownHook hook = mock(ShutdownHook.class);
        // the hook that the handler expects
        handler.hook = hook;
        // MIC will return the exact same hook instance
        when(mic.peekObject()).thenReturn(hook);
        // mock construction of ContextUtil to verify the call without executing real logic
        try (MockedConstruction<ContextUtil> mocked = mockConstruction(ContextUtil.class, (mock, ctx) -> {
            // no special stubbing – just verify later that addOrReplaceShutdownHook was called
        })) {
            // act
            handler.postHandle(mic, model);
            // assert – popObject must be called exactly once; no warning should be added
            verify(mic, times(1)).popObject();
            verify(mic, times(1)).peekObject();
            // verify that ContextUtil.addOrReplaceShutdownHook was invoked with the stored hook
            List<ContextUtil> constructed = mocked.constructed();
            assertEquals(1, constructed.size(), "ContextUtil should be constructed once");
            verify(constructed.get(0), times(1)).addOrReplaceShutdownHook(hook);
        }
    }

    @Test
    void whenTopObjectIsNotHook_thenWarningIsEmittedAndNoPopOccurs() throws Exception {
        // arrange
        handler.inError = false;
        ShutdownHook hook = mock(ShutdownHook.class);
        // expected hook
        handler.hook = hook;
        Object differentObject = new Object();
        when(mic.peekObject()).thenReturn(differentObject);
        // we need a spy to be able to verify the protected addWarn call
        ShutdownHookModelHandler spyHandler = spy(handler);
        // suppress the real addWarn implementation (it just logs)
        doNothing().when(spyHandler).addWarn(anyString());
        // act
        spyHandler.postHandle(mic, model);
        // assert – popObject must NOT be called
        verify(mic, never()).popObject();
        // verify that a warning containing the expected text was issued
        verify(spyHandler, times(1)).addWarn(eq("The object on the top the of the stack is not the hook object pushed earlier."));
    }

    @Test
    void whenHookAndStackObjectAreBothNull_thenRegistrationProceedsWithoutWarning() throws Exception {
        // arrange
        handler.inError = false;
        // stored hook is null
        handler.hook = null;
        // stack also returns null
        when(mic.peekObject()).thenReturn(null);
        try (MockedConstruction<ContextUtil> mocked = mockConstruction(ContextUtil.class)) {
            // act
            handler.postHandle(mic, model);
            // assert
            verify(mic, times(1)).popObject();
            verify(mic, times(1)).peekObject();
            // ContextUtil should have been called with null
            List<ContextUtil> constructed = mocked.constructed();
            assertEquals(1, constructed.size());
            verify(constructed.get(0), times(1)).addOrReplaceShutdownHook(null);
        }
    }

    @Test
    void whenHandlerHasNullContext_thenNPEIsThrown() {
        // arrange – create a handler with a null context (via reflection if needed)
        ShutdownHookModelHandler nullContextHandler = new ShutdownHookModelHandler(null);
        nullContextHandler.inError = false;
        nullContextHandler.hook = mock(ShutdownHook.class);
        when(mic.peekObject()).thenReturn(nullContextHandler.hook);
        // act & assert
        assertThrows(NullPointerException.class, () -> nullContextHandler.postHandle(mic, model), "Expected NullPointerException when Context is null");
    }

    @Test
    void whenMicIsNull_thenNPEIsThrown() {
        // arrange
        handler.inError = false;
        handler.hook = mock(ShutdownHook.class);
        // act & assert
        assertThrows(NullPointerException.class, () -> handler.postHandle(null, model), "Expected NullPointerException when ModelInterpretationContext is null");
    }

    @Test
    void whenPeekObjectThrowsRuntimeException_thenItPropagates() {
        // arrange
        handler.inError = false;
        when(mic.peekObject()).thenThrow(new IllegalStateException("peek failed"));
        // act & assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.postHandle(mic, model));
        assertEquals("peek failed", ex.getMessage());
    }

    @Test
    void whenPopObjectThrowsRuntimeException_afterSuccessfulMatch_thenItPropagates() throws Exception {
        // arrange
        handler.inError = false;
        ShutdownHook hook = mock(ShutdownHook.class);
        handler.hook = hook;
        when(mic.peekObject()).thenReturn(hook);
        doThrow(new IllegalStateException("pop failed")).when(mic).popObject();
        try (MockedConstruction<ContextUtil> mocked = mockConstruction(ContextUtil.class, (mock, ctx) -> {
            // make addOrReplaceShutdownHook a no‑op
            doNothing().when(mock).addOrReplaceShutdownHook(any());
        })) {
            // act & assert
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.postHandle(mic, model));
            assertEquals("pop failed", ex.getMessage());
            // verify that the shutdown hook was indeed registered before the exception
            List<ContextUtil> constructed = mocked.constructed();
            assertEquals(1, constructed.size());
            verify(constructed.get(0), times(1)).addOrReplaceShutdownHook(hook);
        }
    }

    @Test
    void whenContextUtilAddOrReplaceThrows_thenExceptionPropagates() throws Exception {
        // arrange
        handler.inError = false;
        ShutdownHook hook = mock(ShutdownHook.class);
        handler.hook = hook;
        when(mic.peekObject()).thenReturn(hook);
        // mock ContextUtil so that addOrReplaceShutdownHook throws
        try (MockedConstruction<ContextUtil> mocked = mockConstruction(ContextUtil.class, (mock, ctx) -> {
            doThrow(new IllegalArgumentException("invalid hook")).when(mock).addOrReplaceShutdownHook(any());
        })) {
            // act & assert
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.postHandle(mic, model));
            assertEquals("invalid hook", ex.getMessage());
            // verify that popObject was never called because the exception occurs first
            verify(mic, never()).popObject();
            // ensure ContextUtil was constructed
            assertEquals(1, mocked.constructed().size());
        }
    }
}