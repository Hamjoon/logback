package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_SDTest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Use a spy of a real OnConsoleStatusListener to verify lifecycle calls
        OnConsoleStatusListener realListener = new OnConsoleStatusListener();
        OnConsoleStatusListener spyListener = Mockito.spy(realListener);

        // Act: invoke the method under test
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, spyListener);

        // Assert: the listener should be added to the StatusManager
        Mockito.verify(mockStatusManager).add(spyListener);

        // Assert: the listener should receive the Context
        Mockito.verify(spyListener).setContext(mockContext);

        // Assert: the listener should be started (LifeCycle.start())
        Mockito.verify(spyListener).start();
    }
}
