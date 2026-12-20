package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_SDTest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a real OnConsoleStatusListener (it implements LifeCycle)
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Pre‑condition: listener should not be started yet
        assertFalse("Listener should be stopped before adding", listener.isStarted());

        // Act: invoke the helper method
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listener);

        // Assert: the listener was added to the StatusManager
        verify(mockStatusManager, times(1)).add(listener);

        // Assert: the listener was started (LifeCycle.start() should have been called)
        assertTrue("Listener should be started after adding", listener.isStarted());
    }
}
