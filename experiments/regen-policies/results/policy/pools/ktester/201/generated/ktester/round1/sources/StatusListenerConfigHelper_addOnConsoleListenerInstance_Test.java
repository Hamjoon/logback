package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
class StatusListenerConfigHelper_addOnConsoleListenerInstance_Test {

    /**
     * Real objects used by the “happy‑path” tests
     */
    private Context context;

    private StatusManager statusManager;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh ContextBase gives us a clean StatusManager for each test
        context = new ContextBase();
        statusManager = context.getStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no listeners linger between tests (defensive, not strictly required)
        // StatusManager does not expose a clear method, so we just drop references.
        context = null;
        statusManager = null;
    }

    /**
     * Verify that the first listener is added, receives the context and is started.
     * Adding a second listener of the same type must not start it because the
     * StatusManager already contains a listener and therefore rejects the addition.
     */
    @Test
    void addOnConsoleListenerInstanceShouldNotStartSecondListener() {
        OnConsoleStatusListener first = new OnConsoleStatusListener();
        OnConsoleStatusListener second = new OnConsoleStatusListener();
        // first addition – should be added and started
        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, first);
        List<StatusListener> listenersAfterFirst = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, listenersAfterFirst.size(), "Exactly one listener should be present after the first addition");
        assertTrue(first.isStarted(), "The first listener must be started");
        // second addition – the manager will refuse the duplicate, so it must not be started
        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, second);
        List<StatusListener> listenersAfterSecond = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, listenersAfterSecond.size(), "The listener list size must stay unchanged after a duplicate addition");
        assertFalse(second.isStarted(), "The second listener must NOT be started because it was not effectively added");
    }

    /**
     * When the {@link StatusManager#add(StatusListener)} call returns {@code false},
     * the helper must not start the supplied listener.
     *
     * This scenario is exercised with Mockito mocks.
     */
    @Test
    void addOnConsoleListenerInstanceShouldNotStartWhenAddReturnsFalse(@Mock Context mockContext, @Mock StatusManager mockStatusManager) {
        // arrange
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        OnConsoleStatusListener listener = spy(new OnConsoleStatusListener());
        // simulate rejection
        when(mockStatusManager.add(listener)).thenReturn(false);
        // act
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listener);
        // assert
        // context must be set
        verify(listener).setContext(mockContext);
        // add is invoked
        verify(mockStatusManager).add(listener);
        // start must NOT be called
        verify(listener, never()).start();
        assertFalse(listener.isStarted(), "Listener must remain stopped");
    }

    /**
     * Successful addition (StatusManager.add returns {@code true}).
     * Expect: setContext, add and start are each invoked exactly once.
     */
    @Test
    void addOnConsoleListenerInstanceStartsListenerWhenAddReturnsTrue(@Mock Context mockContext, @Mock StatusManager mockStatusManager) {
        // arrange
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        OnConsoleStatusListener listener = spy(new OnConsoleStatusListener());
        // simulate successful addition
        when(mockStatusManager.add(listener)).thenReturn(true);
        // act
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listener);
        // assert
        verify(listener).setContext(mockContext);
        verify(mockStatusManager).add(listener);
        verify(listener).start();
        assertTrue(listener.isStarted(), "Listener should be started after successful addition");
    }

    /**
     * Passing a {@code null} Context should result in a {@link NullPointerException}
     * because the method dereferences the context to obtain the StatusManager.
     */
    @Test
    void addOnConsoleListenerInstanceThrowsNPEWhenContextIsNull() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        assertThrows(NullPointerException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(null, listener), "Calling with a null Context must throw NPE");
    }

    /**
     * Passing a {@code null} listener should result in a {@link NullPointerException}
     * because the method invokes {@code listener.setContext(context)}.
     */
    @Test
    void addOnConsoleListenerInstanceThrowsNPEWhenListenerIsNull() {
        assertThrows(NullPointerException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(context, null), "Calling with a null listener must throw NPE");
    }

    /**
     * If {@code context.getStatusManager()} returns {@code null},
     * the subsequent call to {@code add(listener)} will throw a {@link NullPointerException}.
     */
    @Test
    void addOnConsoleListenerInstanceThrowsNPEWhenStatusManagerIsNull(@Mock Context mockContext) {
        // arrange
        when(mockContext.getStatusManager()).thenReturn(null);
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        // act & assert
        assertThrows(NullPointerException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listener), "When StatusManager is null a NPE should be thrown");
    }

    /**
     * If {@code listener.setContext(context)} throws an {@link IllegalStateException},
     * the exception must propagate and the method must not attempt to add or start the listener.
     */
    @Test
    void addOnConsoleListenerInstancePropagatesExceptionFromSetContext(@Mock Context mockContext, @Mock StatusManager mockStatusManager) {
        // arrange
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        OnConsoleStatusListener listener = mock(OnConsoleStatusListener.class);
        doThrow(new IllegalStateException("setContext failure")).when(listener).setContext(mockContext);
        // act & assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listener), "Exception from setContext should propagate");
        assertEquals("setContext failure", ex.getMessage());
        // verify that add/start were never called
        verify(mockStatusManager, never()).add(any(StatusListener.class));
        verify(listener, never()).start();
    }

    /**
     * If {@code StatusManager.add(listener)} throws an {@link IllegalArgumentException},
     * the exception must propagate and {@code listener.start()} must never be invoked.
     */
    @Test
    void addOnConsoleListenerInstancePropagatesExceptionFromAdd(@Mock Context mockContext, @Mock StatusManager mockStatusManager) {
        // arrange
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        OnConsoleStatusListener listener = spy(new OnConsoleStatusListener());
        when(mockStatusManager.add(listener)).thenThrow(new IllegalArgumentException("add failure"));
        // act & assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listener), "Exception from StatusManager.add should propagate");
        assertEquals("add failure", ex.getMessage());
        // setContext must have been called before the exception
        verify(listener).setContext(mockContext);
        // start must never be called
        verify(listener, never()).start();
    }

    /**
     * When the listener is added successfully (add returns {@code true}) but
     * {@code listener.start()} throws an {@link IllegalStateException},
     * the exception propagates after the context has been set and the listener added.
     */
    @Test
    void addOnConsoleListenerInstancePropagatesExceptionFromStart(@Mock Context mockContext, @Mock StatusManager mockStatusManager) {
        // arrange
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        OnConsoleStatusListener listener = mock(OnConsoleStatusListener.class);
        // setContext works fine
        doNothing().when(listener).setContext(mockContext);
        // add succeeds
        when(mockStatusManager.add(listener)).thenReturn(true);
        // start throws
        doThrow(new IllegalStateException("start failure")).when(listener).start();
        // act & assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listener), "Exception from start should propagate");
        assertEquals("start failure", ex.getMessage());
        // verify the order of calls (setContext -> add -> start)
        InOrder inOrder = inOrder(listener, mockStatusManager);
        inOrder.verify(listener).setContext(mockContext);
        inOrder.verify(mockStatusManager).add(listener);
        inOrder.verify(listener).start();
    }
}
