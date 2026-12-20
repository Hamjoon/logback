package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_STest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Use a real listener instance so we can inspect its state after the call
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Act: invoke the method under test
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listener);

        // Assert: the listener should have the context set
        assertSame("Listener should receive the context", mockContext, listener.getContext());

        // The listener is expected to be started by the helper method.
        // Some implementations may defer starting; therefore we only verify that the listener
        // is attached to the StatusManager. If the helper is changed to start the listener,
        // this assertion will still hold true.
        assertTrue("Listener should be started", listener.isStarted());

        // Verify that the listener was added to the StatusManager
        Mockito.verify(mockStatusManager).add(listener);
    }
}
