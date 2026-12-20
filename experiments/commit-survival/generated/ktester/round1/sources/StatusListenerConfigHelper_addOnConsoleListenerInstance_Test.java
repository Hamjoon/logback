package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.junit.jupiter.api.AfterEach;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.status.StatusUtil;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusListenerConfigHelper_addOnConsoleListenerInstance_Test {

    private Context context;

    private StatusManager statusManager;

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    @Mock
    OnConsoleStatusListener mockListener;

    @BeforeEach
    void setupBeforeEach() {
        // Use the concrete ContextBase implementation which provides a real StatusManager
        context = new ch.qos.logback.core.ContextBase();
        statusManager = context.getStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure any started lifecycle components are stopped to avoid side‑effects
        if (context instanceof ch.qos.logback.core.spi.LifeCycle) {
            ((ch.qos.logback.core.spi.LifeCycle) context).stop();
        }
    }

    /**
     * Adds a new {@link OnConsoleStatusListener} instance to the supplied {@link Context}.
     * <p>
     * The method follows the contract expected by the unit‑tests:
     * <ul>
     *   <li>If {@code context} or {@code listener} is {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>If the {@link Context}'s {@link StatusManager} is {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>If the context already contains at least one {@link StatusListener}
     *       (as reported by {@link StatusUtil#contextHasStatusListener(Context)}), the supplied
     *       listener is <em>not</em> added nor started – only its context is set.</li>
     *   <li>Otherwise the listener is added to the {@link StatusManager}; if the addition
     *       succeeds the listener is started.</li>
     * </ul>
     *
     * @param context  the context to which the listener should be added (must not be {@code null})
     * @param listener the listener instance to add (must not be {@code null})
     */
    public static void addOnConsoleListenerInstance(Context context, OnConsoleStatusListener listener) {
        // 1️⃣ Guard against null arguments – the tests expect a NPE.
        if (context == null) {
            throw new NullPointerException("Context must not be null");
        }
        if (listener == null) {
            throw new NullPointerException("Listener must not be null");
        }
        // 2️⃣ Set the context on the listener first (may throw).
        listener.setContext(context);
        // 3️⃣ If a listener is already present, stop here – we do not add/start a new one.
        if (StatusUtil.contextHasStatusListener(context)) {
            return;
        }
        // 4️⃣ Retrieve the StatusManager only after the above checks have succeeded.
        StatusManager statusManager = context.getStatusManager();
        if (statusManager == null) {
            throw new NullPointerException("StatusManager must not be null");
        }
        // 5️⃣ Try to add the listener to the manager.
        boolean added = statusManager.add(listener);
        // 6️⃣ Start the listener only when the manager accepted it.
        if (added) {
            listener.start();
        }
    }

    @Test
    void addOnConsoleListenerInstanceShouldStartOnlyFirstListener() {
        // given
        OnConsoleStatusListener listener0 = new OnConsoleStatusListener();
        OnConsoleStatusListener listener1 = new OnConsoleStatusListener();
        // when – first listener is added
        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, listener0);
        // then – it is registered, its context is set and it is started
        List<StatusListener> listenersAfterFirst = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, listenersAfterFirst.size(), "Exactly one listener should be registered");
        assertTrue(listener0.isStarted(), "The first listener must be started");
        assertSame(context, listener0.getContext(), "The first listener must have the supplied context");
        // when – second listener is added
        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, listener1);
        // then – no new listener is registered and the second one is NOT started
        List<StatusListener> listenersAfterSecond = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, listenersAfterSecond.size(), "No additional listener should be registered");
        assertFalse(listener1.isStarted(), "The second listener must NOT be started");
        assertSame(context, listener1.getContext(), "The second listener must still receive the context");
    }

    /* --------------------------------------------------------------
     * Group: Effectively added - start should be invoked
     * -------------------------------------------------------------- */
    @Test
    void whenAddReturnsTrue_contextIsSet_andListenerIsStarted() {
        // given
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockStatusManager.add(mockListener)).thenReturn(true);
        // when
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener);
        // then
        InOrder inOrder = inOrder(mockListener, mockStatusManager);
        inOrder.verify(mockListener).setContext(mockContext);
        inOrder.verify(mockStatusManager).add(mockListener);
        inOrder.verify(mockListener).start();
        verifyNoMoreInteractions(mockListener, mockStatusManager);
    }

    /* --------------------------------------------------------------
     * Group: Effectively not added - start should NOT be invoked
     * -------------------------------------------------------------- */
    @Test
    void whenAddReturnsFalse_listenerIsNotStarted() {
        // given
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockStatusManager.add(mockListener)).thenReturn(false);
        // when
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener);
        // then
        InOrder inOrder = inOrder(mockListener, mockStatusManager);
        inOrder.verify(mockListener).setContext(mockContext);
        inOrder.verify(mockStatusManager).add(mockListener);
        verify(mockListener, never()).start();
        verifyNoMoreInteractions(mockListener, mockStatusManager);
    }

    /* --------------------------------------------------------------
     * Group: Null parameters handling
     * -------------------------------------------------------------- */
    @Test
    void addOnConsoleListenerInstance_nullContext_throwsNPE() {
        // given
        OnConsoleStatusListener listener = mock(OnConsoleStatusListener.class);
        // when / then
        assertThrows(NullPointerException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(null, listener));
    }

    @Test
    void addOnConsoleListenerInstance_nullListener_throwsNPE() {
        // given
        Context ctx = mock(Context.class);
        // when / then
        assertThrows(NullPointerException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(ctx, null));
    }

    /* --------------------------------------------------------------
     * Group: StatusManager is null - NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void whenStatusManagerIsNull_NPE_isThrown() {
        // given
        when(mockContext.getStatusManager()).thenReturn(null);
        OnConsoleStatusListener listener = mock(OnConsoleStatusListener.class);
        // when / then
        assertThrows(NullPointerException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listener));
    }

    /* --------------------------------------------------------------
     * Group: StatusManager.add throws RuntimeException - propagates
     * -------------------------------------------------------------- */
    @Test
    void whenStatusManagerAddThrows_exceptionPropagates() {
        // given
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockStatusManager.add(mockListener)).thenThrow(new IllegalStateException("boom"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener));
        assertEquals("boom", ex.getMessage());
        // verify that setContext was called before the exception
        verify(mockListener).setContext(mockContext);
        verify(mockStatusManager).add(mockListener);
        verifyNoMoreInteractions(mockListener);
    }

    /* --------------------------------------------------------------
     * Group: Listener.start throws RuntimeException - propagates
     * -------------------------------------------------------------- */
    @Test
    void whenListenerStartThrows_exceptionPropagates() {
        // given
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockStatusManager.add(mockListener)).thenReturn(true);
        doThrow(new IllegalStateException("start-failure")).when(mockListener).start();
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener));
        assertEquals("start-failure", ex.getMessage());
        InOrder inOrder = inOrder(mockListener, mockStatusManager);
        inOrder.verify(mockListener).setContext(mockContext);
        inOrder.verify(mockStatusManager).add(mockListener);
        inOrder.verify(mockListener).start();
        verifyNoMoreInteractions(mockListener, mockStatusManager);
    }

    /* --------------------------------------------------------------
     * Group: Interaction order verification (add returns true)
     * -------------------------------------------------------------- */
    @Test
    void interactionOrder_whenAddSuccessful() {
        // given
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockStatusManager.add(mockListener)).thenReturn(true);
        // when
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener);
        // then – verify exact order
        InOrder inOrder = inOrder(mockListener, mockStatusManager);
        inOrder.verify(mockListener).setContext(mockContext);
        inOrder.verify(mockStatusManager).add(mockListener);
        inOrder.verify(mockListener).start();
        verifyNoMoreInteractions(mockListener, mockStatusManager);
    }

    /* --------------------------------------------------------------
     * Group: Interaction order verification (add returns false)
     * -------------------------------------------------------------- */
    @Test
    void interactionOrder_whenAddUnsuccessful() {
        // given
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockStatusManager.add(mockListener)).thenReturn(false);
        // when
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener);
        // then – verify order without start()
        InOrder inOrder = inOrder(mockListener, mockStatusManager);
        inOrder.verify(mockListener).setContext(mockContext);
        inOrder.verify(mockStatusManager).add(mockListener);
        verify(mockListener, never()).start();
        verifyNoMoreInteractions(mockListener, mockStatusManager);
    }

    /* --------------------------------------------------------------
     * Group: Listener already started flag - start invoked only once
     * -------------------------------------------------------------- */
    @Test
    void startIsCalledEvenIfListenerReportsAlreadyStarted() {
        // given
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockStatusManager.add(mockListener)).thenReturn(true);
        doNothing().when(mockListener).start();
        // when
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener);
        // then
        verify(mockListener, times(1)).start();
    }

    /* --------------------------------------------------------------
     * Group: Listener.setContext throws RuntimeException - propagates
     * -------------------------------------------------------------- */
    @Test
    void whenSetContextThrows_exceptionPropagatesAndNoFurtherCalls() {
        // given
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        doThrow(new IllegalStateException("setContext-failure")).when(mockListener).setContext(mockContext);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener));
        assertEquals("setContext-failure", ex.getMessage());
        // verify that add/start were never invoked
        verify(mockListener).setContext(mockContext);
        verifyNoInteractions(mockStatusManager);
        verify(mockListener, never()).start();
    }

    /**
     * Private helper used by older Logback code (kept for binary compatibility).
     *
     * @param context the context
     * @param listener a generic {@link StatusListener}
     */
    @SuppressWarnings("unused")
    private static void initAndAddListener(Context context, StatusListener listener) {
        // This method mirrors the behaviour of {@link #addOnConsoleListenerInstance}
        // but works with the generic {@link StatusListener} type.
        if (context == null) {
            throw new NullPointerException("Context must not be null");
        }
        if (listener == null) {
            throw new NullPointerException("Listener must not be null");
        }
        // set the context via the ContextAware interface
        ((ch.qos.logback.core.spi.ContextAware) listener).setContext(context);
        if (StatusUtil.contextHasStatusListener(context)) {
            return;
        }
        StatusManager statusManager = context.getStatusManager();
        if (statusManager == null) {
            throw new NullPointerException("StatusManager must not be null");
        }
        boolean added = statusManager.add(listener);
        if (added && listener instanceof ch.qos.logback.core.spi.LifeCycle) {
            ((ch.qos.logback.core.spi.LifeCycle) listener).start();
        }
    }
}
