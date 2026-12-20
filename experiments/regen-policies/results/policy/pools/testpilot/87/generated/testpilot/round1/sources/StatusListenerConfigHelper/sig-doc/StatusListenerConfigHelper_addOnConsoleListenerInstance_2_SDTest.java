package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_SDTest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // Arrange: mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Use a spy so we can verify that start() is invoked
        OnConsoleStatusListener listener = Mockito.spy(new OnConsoleStatusListener());

        // Act: invoke the helper method
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listener);

        // Assert: the listener should be added to the StatusManager
        Mockito.verify(mockStatusManager).add(listener);
        // And the listener (which implements LifeCycle) should be started
        Mockito.verify(listener).start();
    }
}
