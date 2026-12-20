package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_SBDTest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // Arrange: create mocks
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        OnConsoleStatusListener mockListener = Mockito.mock(OnConsoleStatusListener.class);

        // Context should return the mocked StatusManager
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Simulate successful addition to the StatusManager
        Mockito.when(mockStatusManager.add(mockListener)).thenReturn(true);

        // Act: invoke the method under test
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener);

        // Assert: verify interactions
        Mockito.verify(mockListener).setContext(mockContext);
        Mockito.verify(mockContext).getStatusManager();          // <-- expected interaction
        Mockito.verify(mockStatusManager).add(mockListener);
        Mockito.verify(mockListener).start();

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockContext, mockStatusManager, mockListener);
    }
}
