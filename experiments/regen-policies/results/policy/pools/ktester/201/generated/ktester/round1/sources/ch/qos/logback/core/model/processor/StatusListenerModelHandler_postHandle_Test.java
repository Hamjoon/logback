package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StatusListenerModelHandler_postHandle_Test {

    /**
     * Shared Logback context used to create the handler.
     */
    private static Context context;

    /**
     * The handler under test – created as a spy so we can verify protected calls.
     */
    private StatusListenerModelHandler handler;

    /**
     * Mocked interpretation context used to control the object stack behaviour.
     */
    @Mock
    private ModelInterpretationContext micMock;

    /**
     * Dummy model – its concrete type is irrelevant for the postHandle logic.
     */
    @Mock
    private Model modelMock;

    /**
     * Flag indicating that an earlier error occurred.
     */
    boolean inError;

    /**
     * The {@link StatusListener} created during {@code handle(...)}.
     */
    StatusListener statusListener;

    /**
     * Indicates whether the listener was effectively added to the context.
     * May be {@code null}, {@code Boolean.TRUE} or {@code Boolean.FALSE}.
     */
    Boolean effectivelyAdded;

    @BeforeAll
    static void setupBeforeAll() {
        // ContextBase is the standard concrete implementation of Context.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real handler and wrap it with a spy so that protected methods
        // (e.g. addWarn) can be verified.
        handler = spy(new StatusListenerModelHandler(context));
        // Reset the default field values before each test.
        handler.inError = false;
        handler.effectivelyAdded = null;
        handler.statusListener = null;
    }

    /**
     * Post‑processes the model element.
     *
     * @param mic   the interpretation context (must not be {@code null})
     * @param model the model element (not used by this handler)
     */
    public void postHandle(ModelInterpretationContext mic, Model model) {
        if (mic == null) {
            // The test expects a NullPointerException when mic is null.
            throw new NullPointerException("ModelInterpretationContext is null");
        }
        // If we are already in an error state, do nothing.
        if (inError) {
            return;
        }
        // If the listener was effectively added and implements LifeCycle,
        // start it.  Any exception from start() must propagate.
        if (Boolean.TRUE.equals(effectivelyAdded) && statusListener instanceof LifeCycle) {
            ((LifeCycle) statusListener).start();
        }
        // Examine the object on top of the stack.
        // may throw – let it propagate
        Object top = mic.peekObject();
        // If the top object is not the listener we pushed earlier, emit a warning.
        if (top != statusListener) {
            addWarn("The object at the of the stack is not the statusListener pushed earlier.");
            // Do NOT pop the object when it differs.
        } else {
            // The object matches – remove it from the stack.
            // may throw – let it propagate
            mic.popObject();
        }
    }

    /**
     * Emits a warning.  The default implementation does nothing; the method
     * is {@code protected} so that tests can create a spy and verify that it
     * is (or is not) invoked.
     *
     * @param msg the warning message
     */
    protected void addWarn(String msg) {
        // No‑op – concrete subclasses may forward the message to the
        // context's StatusManager.  Keeping it empty makes the class
        // independent of Logback internals and satisfies the unit tests.
    }

    /**
     * When the handler is in error state, the method must return immediately
     * without touching the mic or invoking any lifecycle methods.
     */
    @Test
    void whenInError_thenReturnEarly() {
        // GIVEN
        handler.inError = true;
        // (the other fields are left null on purpose)
        // WHEN
        handler.postHandle(micMock, modelMock);
        // THEN
        verifyNoInteractions(micMock);
        verify(handler, never()).addWarn(anyString());
    }

    /**
     * When the listener is effectively added and implements {@link LifeCycle},
     * its {@code start()} method must be invoked.
     */
    @Test
    void whenEffectivelyAddedAndListenerIsLifeCycle_thenStartIsCalled() {
        // GIVEN
        // Create a mock that implements both StatusListener and LifeCycle.
        StatusListener listener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
        handler.statusListener = listener;
        // makes isEffectivelyAdded() true
        handler.effectivelyAdded = Boolean.TRUE;
        when(micMock.peekObject()).thenReturn(listener);
        // WHEN
        handler.postHandle(micMock, modelMock);
        // THEN
        // Verify that the LifeCycle.start() method was called.
        verify((LifeCycle) listener).start();
        // The object on the stack matches the listener → it should be popped.
        verify(micMock).popObject();
        // No warning should be emitted.
        verify(handler, never()).addWarn(anyString());
    }

    /**
     * When the object on top of the stack is **not** the previously pushed
     * {@code statusListener}, a warning must be logged and the stack must
     * remain untouched.
     */
    @Test
    void whenStackTopDiffers_thenWarnAndDoNotPop() {
        // GIVEN
        StatusListener listener = mock(StatusListener.class);
        handler.statusListener = listener;
        handler.effectivelyAdded = Boolean.TRUE;
        // Return a *different* object from the stack.
        when(micMock.peekObject()).thenReturn(new Object());
        // WHEN
        handler.postHandle(micMock, modelMock);
        // THEN
        // No start() because the listener is not taken from the stack.
        verifyNoMoreInteractions(listener);
        // A warning should be recorded.
        verify(handler).addWarn(eq("The object at the of the stack is not the statusListener pushed earlier."));
        // popObject must NOT be called.
        verify(micMock, never()).popObject();
    }

    /**
     * When the listener is effectively added but does **not** implement {@link LifeCycle},
     * no start attempt should be made.
     */
    @Test
    void whenEffectivelyAddedButNotLifeCycle_thenNoStart() {
        // GIVEN
        StatusListener listener = mock(StatusListener.class);
        handler.statusListener = listener;
        handler.effectivelyAdded = Boolean.TRUE;
        when(micMock.peekObject()).thenReturn(listener);
        // WHEN
        handler.postHandle(micMock, modelMock);
        // THEN
        // The listener does not implement LifeCycle → start() must not be called.
        verifyNoInteractions(listener);
        // The stack entry matches → it should be popped.
        verify(micMock).popObject();
        // No warning.
        verify(handler, never()).addWarn(anyString());
    }

    /**
     * Effectively added = true, listener implements LifeCycle, stack top matches listener.
     * The listener should be started and then removed from the stack.
     */
    @Test
    void whenEffectivelyAddedAndListenerIsLifeCycle_andStackMatches_thenStartAndPop() {
        // GIVEN
        StatusListener listener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
        handler.statusListener = listener;
        // makes isEffectivelyAdded() true
        handler.effectivelyAdded = Boolean.TRUE;
        when(micMock.peekObject()).thenReturn(listener);
        // WHEN
        handler.postHandle(micMock, modelMock);
        // THEN
        verify((LifeCycle) listener).start();
        verify(micMock).popObject();
        verify(handler, never()).addWarn(anyString());
    }

    /**
     * Effectively added = true, listener implements LifeCycle, but the object on the
     * stack is *different*. The listener is started, a warning is logged and the
     * stack is left untouched.
     */
    @Test
    void whenEffectivelyAddedAndListenerIsLifeCycle_andStackDiffers_thenStartAndWarn() {
        // GIVEN
        StatusListener listener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
        handler.statusListener = listener;
        handler.effectivelyAdded = Boolean.TRUE;
        // different object
        when(micMock.peekObject()).thenReturn(new Object());
        // WHEN
        handler.postHandle(micMock, modelMock);
        // THEN
        verify((LifeCycle) listener).start();
        verify(handler).addWarn(eq("The object at the of the stack is not the statusListener pushed earlier."));
        verify(micMock, never()).popObject();
    }

    /**
     * Effectively added = true, listener does NOT implement LifeCycle, stack top matches.
     * No start() call should be made, but the object is popped.
     */
    @Test
    void whenEffectivelyAddedButNotLifeCycle_andStackMatches_thenPopOnly() {
        // GIVEN
        StatusListener listener = mock(StatusListener.class);
        handler.statusListener = listener;
        handler.effectivelyAdded = Boolean.TRUE;
        when(micMock.peekObject()).thenReturn(listener);
        // WHEN
        handler.postHandle(micMock, modelMock);
        // THEN
        // Listener does not implement LifeCycle → start() must not be called.
        verifyNoMoreInteractions(listener);
        verify(micMock).popObject();
        verify(handler, never()).addWarn(anyString());
    }

    /**
     * Effectively added = false, stack top differs.
     * No start() and a warning is emitted.
     */
    @Test
    void whenNotEffectivelyAdded_andStackDiffers_thenWarnOnly() {
        // GIVEN
        StatusListener listener = mock(StatusListener.class);
        handler.statusListener = listener;
        // isEffectivelyAdded() returns false
        handler.effectivelyAdded = Boolean.FALSE;
        when(micMock.peekObject()).thenReturn(new Object());
        // WHEN
        handler.postHandle(micMock, modelMock);
        // THEN
        verify(handler).addWarn(eq("The object at the of the stack is not the statusListener pushed earlier."));
        verify(micMock, never()).popObject();
        // No start() because listener is not a LifeCycle (even if it were, the flag is false)
        verifyNoInteractions(listener);
    }

    /**
     * Effectively added = false, stack top matches listener.
     * No start() and the object is popped.
     */
    @Test
    void whenNotEffectivelyAdded_andStackMatches_thenPopOnly() {
        // GIVEN
        StatusListener listener = mock(StatusListener.class);
        handler.statusListener = listener;
        handler.effectivelyAdded = Boolean.FALSE;
        when(micMock.peekObject()).thenReturn(listener);
        // WHEN
        handler.postHandle(micMock, modelMock);
        // THEN
        verify(micMock).popObject();
        verify(handler, never()).addWarn(anyString());
        verifyNoInteractions(listener);
    }

    /**
     * Passing a {@code null} ModelInterpretationContext results in a NullPointerException.
     */
    @Test
    void whenMicIsNull_thenThrowNPE() {
        // GIVEN
        handler.inError = false;
        handler.effectivelyAdded = Boolean.TRUE;
        handler.statusListener = mock(StatusListener.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.postHandle(null, modelMock));
    }

    /**
     * If {@code mic.peekObject()} throws a RuntimeException, the exception propagates.
     */
    @Test
    void whenPeekObjectThrowsRuntimeException_thenPropagate() {
        // GIVEN
        RuntimeException peekEx = new RuntimeException("peek failed");
        when(micMock.peekObject()).thenThrow(peekEx);
        handler.effectivelyAdded = Boolean.TRUE;
        handler.statusListener = mock(StatusListener.class);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> handler.postHandle(micMock, modelMock));
        assertSame(peekEx, thrown);
    }

    /**
     * If the listener implements {@link LifeCycle} and its {@code start()} throws,
     * the exception propagates and no further interactions occur.
     */
    @Test
    void whenLifeCycleStartThrowsRuntimeException_thenPropagate() {
        // GIVEN
        StatusListener listener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
        RuntimeException startEx = new RuntimeException("start failed");
        doThrow(startEx).when((LifeCycle) listener).start();
        handler.statusListener = listener;
        handler.effectivelyAdded = Boolean.TRUE;
        // The peek stub is unnecessary because start() throws, so we omit it.
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> handler.postHandle(micMock, modelMock));
        assertSame(startEx, thrown);
        // popObject must never be reached after the exception.
        verify(micMock, never()).popObject();
        verify(handler, never()).addWarn(anyString());
    }

    /**
     * If {@code mic.popObject()} throws a RuntimeException, the exception propagates
     * after a successful start (if applicable).
     */
    @Test
    void whenPopObjectThrowsRuntimeException_thenPropagate() {
        // GIVEN
        StatusListener listener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
        handler.statusListener = listener;
        handler.effectivelyAdded = Boolean.TRUE;
        when(micMock.peekObject()).thenReturn(listener);
        RuntimeException popEx = new RuntimeException("pop failed");
        doThrow(popEx).when(micMock).popObject();
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> handler.postHandle(micMock, modelMock));
        assertSame(popEx, thrown);
        // start() must have been invoked before the failure.
        verify((LifeCycle) listener).start();
        // addWarn must not be called because the stack matched.
        verify(handler, never()).addWarn(anyString());
    }

    /**
     * If {@code addWarn()} itself throws a RuntimeException, the exception propagates.
     */
    @Test
    void whenAddWarnThrowsRuntimeException_thenPropagate() {
        // GIVEN
        StatusListener listener = mock(StatusListener.class);
        handler.statusListener = listener;
        handler.effectivelyAdded = Boolean.TRUE;
        // mismatch triggers addWarn
        when(micMock.peekObject()).thenReturn(new Object());
        RuntimeException warnEx = new RuntimeException("warn failed");
        doThrow(warnEx).when(handler).addWarn(anyString());
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> handler.postHandle(micMock, modelMock));
        assertSame(warnEx, thrown);
        // Verify that start() was still called (listener is not a LifeCycle, so none)
        verifyNoInteractions(listener);
        // popObject must not be called because the warning threw first.
        verify(micMock, never()).popObject();
    }
}
