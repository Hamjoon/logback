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
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // Create a real listener instance
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Act: add the listener via the helper
        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, listener);

        // Assert: the listener should have the supplied context
        assertSame("Listener should have the supplied context", context, listener.getContext());

        // Assert: the listener should be registered with the StatusManager exactly once
        Mockito.verify(statusManager, Mockito.times(1)).add(listener);
        // No further interactions should have occurred
        Mockito.verifyNoMoreInteractions(statusManager);
    }
}
