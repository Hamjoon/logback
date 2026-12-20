package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_STest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Arrange: mock the listener we want to add
        OnConsoleStatusListener mockListener = mock(OnConsoleStatusListener.class);

        // Act: invoke the helper method
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, mockListener);

        // Assert: the listener should have been given the context
        verify(mockListener, times(1)).setContext(mockContext);

        // Assert: the listener should have been added to the status manager
        verify(mockStatusManager, times(1)).add(mockListener);
    }
}
