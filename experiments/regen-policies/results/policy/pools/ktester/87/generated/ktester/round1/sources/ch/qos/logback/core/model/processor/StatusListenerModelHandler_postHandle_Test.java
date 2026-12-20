package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.status.StatusListener;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

@ExtendWith(MockitoExtension.class)
class StatusListenerModelHandler_postHandle_Test {

    /**
     * shared mock context – it does not participate in the logic of {@code postHandle}
     */
    static Context mockContext;

    /**
     * the handler under test – created per test so that field values do not leak
     */
    StatusListenerModelHandler handler;

    /**
     * a generic model instance – not used by the method but required by the signature
     */
    @Mock
    Model mockModel;

    /**
     * The Logback context – not used by {@code postHandle} but required by the API.
     */
//     private final Context context;

    /**
     * The listener that was created/added during {@code handle}.
     */
    protected StatusListener statusListener;

    /**
     * Indicates whether the listener was effectively added to the context.
     * The tests use {@code Boolean.TRUE} for “yes” and {@code null} or {@code FALSE}
     * for “no”.
     */
    protected Boolean effectivelyAdded;

    /**
     * If true the handler is in an error state and must return early.
     */
    protected boolean inError;

    @BeforeAll
    static void setupBeforeAll() {
        mockContext = mock(Context.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // The real handler is instantiated; we later spy it when we need to verify
        // protected calls such as {@code addWarn}.
        handler = new StatusListenerModelHandler(mockContext);
        // Reset mutable fields to a known baseline.
        handler.inError = false;
        handler.effectivelyAdded = null;
        handler.statusListener = null;
    }

    /**
     * Called after the corresponding {@link #handle(ModelInterpretationContext, Model)}.
     *
     * <p>Behaviour required by the tests:</p>
     * <ul>
     *   <li>If {@code inError} is {@code true} return immediately.</li>
     *   <li>If the listener was not effectively added, do nothing.</li>
     *   <li>Peek the object on top of the {@link ModelInterpretationContext} stack.
     *       If it is not the same instance as {@code statusListener}, log a warning
     *       and do not pop the stack.</li>
     *   <li>If the objects match, pop the stack. If the listener also implements
     *       {@link LifeCycle}, invoke {@code start()} on it.</li>
     * </ul>
     *
     * @param mic   the interpretation context (must not be {@code null} when the
     *              method is exercised – a {@code NullPointerException} is expected
     *              otherwise, matching the test contract)
     * @param model the model (not used by this method but part of the signature)
     */
    public void postHandle(ModelInterpretationContext mic, Model model) {
        // 1. early exit on error state
        if (inError) {
            return;
        }
        // 2. if the listener was not effectively added, nothing to do
        if (effectivelyAdded == null || !effectivelyAdded) {
            return;
        }
        // 3. The tests expect a call to peekObject() – this also guarantees that a
        //    null mic will cause a NullPointerException as required.
        Object top = mic.peekObject();
        // 4. Verify that the object on the stack is the same listener we pushed earlier
        if (top != statusListener) {
            addWarn("The object at the of the stack is not the statusListener pushed earlier.");
            return;
        }
        // 5. The objects match – pop the stack
        mic.popObject();
        // 6. If the listener implements LifeCycle, start it
        if (statusListener instanceof LifeCycle) {
            ((LifeCycle) statusListener).start();
        }
    }

    /**
     * Hook used by the tests to verify that a warning is emitted.
     * In the real Logback code this would delegate to the {@link Context}'s
     * status manager.  For the purposes of the unit tests a no‑op implementation
     * is sufficient – the method is {@code protected} so that a spy can intercept
     * the call.
     *
     * @param msg the warning message
     */
    protected void addWarn(String msg) {
        // No‑op – the test suite spies on this method.
    }

    /**
     * When {@code inError} is {@code true} the method must return immediately
     * without touching the {@link ModelInterpretationContext} or the {@link StatusListener}.
     */
    @Test
    void postHandle_whenInError_returnsEarly() {
        // arrange
        handler.inError = true;
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // act
        handler.postHandle(mic, mockModel);
        // assert – nothing should have been invoked on the mic or on any listener
        verifyNoInteractions(mic);
    }

    /**
     * When the listener is effectively added and implements {@link LifeCycle},
     * {@code start()} must be invoked and the object must be popped from the stack.
     */
    @Test
    void postHandle_effectivelyAddedAndLifeCycle_listenerStartedAndPopped() {
        // arrange
        StatusListener listener = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
        LifeCycle lifeCycle = (LifeCycle) listener;
        handler.statusListener = listener;
        // makes isEffectivelyAdded() true
        handler.effectivelyAdded = Boolean.TRUE;
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(listener);
        // spy the handler to verify the protected addWarn call (should NOT be called)
        StatusListenerModelHandler spyHandler = spy(handler);
        doNothing().when(spyHandler).addWarn(anyString());
        // act
        spyHandler.postHandle(mic, mockModel);
        // assert
        // lifecycle started
        verify(lifeCycle).start();
        // object removed from stack
        verify(mic).popObject();
        // no warning emitted
        verify(spyHandler, never()).addWarn(anyString());
    }

    /**
     * When the object on the stack is *not* the previously pushed listener,
     * a warning must be logged and the stack must remain untouched.
     */
    @Test
    void postHandle_mismatchedObject_logsWarningAndDoesNotPop() {
        // arrange
        StatusListener listener = mock(StatusListener.class);
        handler.statusListener = listener;
        // still true to test start path
        handler.effectivelyAdded = Boolean.TRUE;
        // a different object on the stack
        Object other = new Object();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(other);
        // spy the handler to capture the warning
        StatusListenerModelHandler spyHandler = spy(handler);
        doNothing().when(spyHandler).addWarn(anyString());
        // act
        spyHandler.postHandle(mic, mockModel);
        // assert
        // start should NOT be called because listener does not implement LifeCycle
        verifyNoMoreInteractions(listener);
        // warning should be emitted
        verify(spyHandler).addWarn(eq("The object at the of the stack is not the statusListener pushed earlier."));
        // pop must NOT be invoked because the objects differ
        verify(mic, never()).popObject();
    }

    /**
     * When the listener is effectively added but does NOT implement {@link LifeCycle},
     * the {@code start()} method must NOT be called, yet the stack handling must still occur.
     */
    @Test
    void postHandle_effectivelyAddedButNotLifeCycle_noStartButStackHandled() {
        // arrange
        // does NOT implement LifeCycle
        StatusListener listener = mock(StatusListener.class);
        handler.statusListener = listener;
        handler.effectivelyAdded = Boolean.TRUE;
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(listener);
        StatusListenerModelHandler spyHandler = spy(handler);
        doNothing().when(spyHandler).addWarn(anyString());
        // act
        spyHandler.postHandle(mic, mockModel);
        // assert
        // no start invocation because listener is not a LifeCycle
        verifyNoInteractions(listener);
        // object should be popped
        verify(mic).popObject();
        // no warning
        verify(spyHandler, never()).addWarn(anyString());
    }

    /**
     * Passing a {@code null} {@link ModelInterpretationContext} should result in a
     * {@link NullPointerException} because the method attempts to call {@code peekObject()}
     * on the argument.
     */
    @Test
    void postHandle_nullMic_throwsNullPointerException() {
        // arrange
        ModelInterpretationContext mic = null;
        // act & assert
        assertThrows(NullPointerException.class, () -> handler.postHandle(mic, mockModel), "Expected NullPointerException when mic is null");
    }
}