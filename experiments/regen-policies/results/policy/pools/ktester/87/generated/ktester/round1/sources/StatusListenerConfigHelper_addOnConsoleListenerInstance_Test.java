package ch.qos.logback.core.util;

import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class StatusListenerConfigHelper_addOnConsoleListenerInstance_Test {

    /**
     * The context used for each test.
     */
    private Context context;

    /**
     * Cached reference to the context's status manager.
     */
    private StatusManager statusManager;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context for every test to avoid cross‑test contamination.
        context = new ContextBase();
        statusManager = context.getStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the listeners that might have been added during the test.
        // StatusManager does not expose a clear method, but creating a new Context in the next test
        // gives us a clean slate, so we simply drop references here.
        context = null;
        statusManager = null;
    }

    @Test
    void addOnConsoleListenerInstanceShouldNotStartSecondListener() {
        // GIVEN – two distinct console listeners
        OnConsoleStatusListener firstListener = new OnConsoleStatusListener();
        OnConsoleStatusListener secondListener = new OnConsoleStatusListener();
        // WHEN – the first listener is added
        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, firstListener);
        // THEN – it is registered and started
        List<StatusListener> listenersAfterFirst = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, listenersAfterFirst.size(), "Exactly one listener should be present after the first addition");
        assertTrue(firstListener.isStarted(), "The first listener must be started after being successfully added");
        // WHEN – the second listener is added (duplicate)
        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, secondListener);
        // THEN – the manager still contains only the first listener and the second one is not started
        List<StatusListener> listenersAfterSecond = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, listenersAfterSecond.size(), "The status manager must still contain only one listener after attempting to add a duplicate");
        assertFalse(secondListener.isStarted(), "A duplicate listener must not be started");
    }

    /* -------------------------------------------------------------
     *  1. Listener added successfully (StatusManager.add returns true)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Listener added successfully – start() is invoked")
    void listenerAddedSuccessfully() {
        // Mock collaborators
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        OnConsoleStatusListener mockListener = mock(OnConsoleStatusListener.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockStatusManager.add(mockListener)).thenReturn(true);
        // CALL the method under test
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener);
        // VERIFY interactions
        verify(mockListener, times(1)).setContext(mockContext);
        verify(mockStatusManager, times(1)).add(mockListener);
        verify(mockListener, times(1)).start();
    }

    /* -------------------------------------------------------------
     *  2. Listener not added (StatusManager.add returns false)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Listener not added – start() is NOT invoked")
    void listenerNotAdded() {
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        OnConsoleStatusListener mockListener = mock(OnConsoleStatusListener.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockStatusManager.add(mockListener)).thenReturn(false);
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener);
        verify(mockListener, times(1)).setContext(mockContext);
        verify(mockStatusManager, times(1)).add(mockListener);
        // start must not be called
        verify(mockListener, never()).start();
    }

    /* -------------------------------------------------------------
     *  3. Null context parameter
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Null context – NullPointerException is thrown")
    void nullContextThrowsNPE() {
        OnConsoleStatusListener mockListener = mock(OnConsoleStatusListener.class);
        // No need to stub anything – the method will dereference the null context.
        assertThrows(NullPointerException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(null, mockListener));
    }

    /* -------------------------------------------------------------
     *  4. Null listener parameter
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Null listener – NullPointerException is thrown")
    void nullListenerThrowsNPE() {
        Context mockContext = mock(Context.class);
        // The method dereferences the listener first, so NPE is expected.
        assertThrows(NullPointerException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, null));
    }

    /* -------------------------------------------------------------
     *  5. Null StatusManager (context.getStatusManager() returns null)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Null StatusManager – NullPointerException is thrown")
    void nullStatusManagerThrowsNPE() {
        Context mockContext = mock(Context.class);
        OnConsoleStatusListener mockListener = mock(OnConsoleStatusListener.class);
        when(mockContext.getStatusManager()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener));
    }

    /* -------------------------------------------------------------
     *  6. StatusManager.add throws RuntimeException
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("StatusManager.add throws IllegalStateException – exception propagates")
    void statusManagerAddThrowsException() {
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        OnConsoleStatusListener mockListener = mock(OnConsoleStatusListener.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockStatusManager.add(mockListener)).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener));
        assertEquals("boom", ex.getMessage());
        // setContext should have been called before the exception
        verify(mockListener, times(1)).setContext(mockContext);
    }

    /* -------------------------------------------------------------
     *  7. Listener.setContext throws RuntimeException
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Listener.setContext throws IllegalArgumentException – exception propagates")
    void listenerSetContextThrowsException() {
        Context mockContext = mock(Context.class);
        OnConsoleStatusListener mockListener = mock(OnConsoleStatusListener.class);
        // Force setContext to throw
        doThrow(new IllegalArgumentException("bad context")).when(mockListener).setContext(mockContext);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener));
        assertEquals("bad context", ex.getMessage());
        // Ensure add() was never invoked because the exception occurs first
        verify(mockContext, never()).getStatusManager();
    }

    /* -------------------------------------------------------------
     *  8. Listener.start throws RuntimeException
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Listener.start throws IllegalStateException – exception propagates")
    void listenerStartThrowsException() {
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        OnConsoleStatusListener mockListener = mock(OnConsoleStatusListener.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockStatusManager.add(mockListener)).thenReturn(true);
        doThrow(new IllegalStateException("cannot start")).when(mockListener).start();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener));
        assertEquals("cannot start", ex.getMessage());
        verify(mockListener, times(1)).setContext(mockContext);
        verify(mockStatusManager, times(1)).add(mockListener);
        // start was attempted and threw
        verify(mockListener, times(1)).start();
    }
}
