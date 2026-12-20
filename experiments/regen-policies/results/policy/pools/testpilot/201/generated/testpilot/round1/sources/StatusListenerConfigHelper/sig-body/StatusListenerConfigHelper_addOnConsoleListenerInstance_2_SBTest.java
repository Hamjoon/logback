package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusListenerConfigHelper#addOnConsoleListenerInstance(Context, OnConsoleStatusListener)}.
 */
public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_SBTest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // ----- Arrange -------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        OnConsoleStatusListener mockListener = Mockito.mock(OnConsoleStatusListener.class);

        // Context returns the mocked StatusManager
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ----- Act & Assert – case where add() returns true -----------------
        Mockito.when(mockStatusManager.add(mockListener)).thenReturn(true);

        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener);

        // Verify that the listener received the context
        Mockito.verify(mockListener).setContext(mockContext);
        // Verify that the listener was added to the StatusManager
        Mockito.verify(mockStatusManager).add(mockListener);
        // Verify that the listener was started because add() returned true
        Mockito.verify(mockListener).start();

        // ----- Reset mocks for the next scenario ----------------------------
        Mockito.reset(mockListener, mockStatusManager);
        // Re‑stub the context to return the same mock StatusManager
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // This time add() returns false
        Mockito.when(mockStatusManager.add(mockListener)).thenReturn(false);

        // ----- Act & Assert – case where add() returns false ----------------
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener);

        // Verify that the listener still receives the context
        Mockito.verify(mockListener).setContext(mockContext);
        // Verify that the listener was attempted to be added
        Mockito.verify(mockStatusManager).add(mockListener);
        // Verify that start() was NOT called because add() returned false
        Mockito.verify(mockListener, Mockito.never()).start();
    }
}
