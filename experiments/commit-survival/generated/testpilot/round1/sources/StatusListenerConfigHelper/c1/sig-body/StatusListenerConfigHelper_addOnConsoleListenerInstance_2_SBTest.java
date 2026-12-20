package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_SBTest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // Mocks
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Listener that will be effectively added (add returns true)
        OnConsoleStatusListener listenerAdded = mock(OnConsoleStatusListener.class);
        // Listener that will NOT be effectively added (add returns false)
        OnConsoleStatusListener listenerNotAdded = mock(OnConsoleStatusListener.class);

        // Stub the add(...) calls
        when(mockStatusManager.add(listenerAdded)).thenReturn(true);
        when(mockStatusManager.add(listenerNotAdded)).thenReturn(false);

        // First call – should start the listener
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listenerAdded);
        // Second call – should NOT start the listener
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listenerNotAdded);

        // Verify that setContext was called for both listeners
        verify(listenerAdded).setContext(mockContext);
        verify(listenerNotAdded).setContext(mockContext);

        // Verify that add was invoked on the status manager with the correct listeners
        verify(mockStatusManager).add(listenerAdded);
        verify(mockStatusManager).add(listenerNotAdded);

        // Verify that start() was called only for the listener that was effectively added
        verify(listenerAdded).start();
        verify(listenerNotAdded, never()).start();
    }
}
