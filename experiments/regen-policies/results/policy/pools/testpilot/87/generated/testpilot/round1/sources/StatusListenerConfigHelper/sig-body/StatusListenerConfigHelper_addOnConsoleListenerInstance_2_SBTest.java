package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.InOrder;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_SBTest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Listener that will be "effectively added" (add returns true)
        OnConsoleStatusListener listenerAdded = mock(OnConsoleStatusListener.class);
        when(mockStatusManager.add(listenerAdded)).thenReturn(true);

        // Listener that will NOT be "effectively added" (add returns false)
        OnConsoleStatusListener listenerNotAdded = mock(OnConsoleStatusListener.class);
        when(mockStatusManager.add(listenerNotAdded)).thenReturn(false);

        // ----- Act -----------------------------------------------------------
        // Call the method for both listeners
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listenerAdded);
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listenerNotAdded);

        // ----- Assert ---------------------------------------------------------
        // Verify that setContext was called for both listeners
        verify(listenerAdded).setContext(mockContext);
        verify(listenerNotAdded).setContext(mockContext);

        // Verify that the status manager's add method was called with the correct listeners
        verify(mockStatusManager).add(listenerAdded);
        verify(mockStatusManager).add(listenerNotAdded);

        // Verify that start() was called only for the listener that was effectively added
        verify(listenerAdded).start();
        verify(listenerNotAdded, never()).start();

        // Additionally, ensure the calls happened in the expected order for the first listener
        InOrder inOrder = inOrder(listenerAdded, mockStatusManager);
        inOrder.verify(listenerAdded).setContext(mockContext);
        inOrder.verify(mockStatusManager).add(listenerAdded);
        inOrder.verify(listenerAdded).start();
    }
}
