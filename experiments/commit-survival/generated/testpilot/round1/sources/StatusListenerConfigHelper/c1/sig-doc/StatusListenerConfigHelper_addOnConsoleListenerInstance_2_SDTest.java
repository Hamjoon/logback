package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_SDTest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Use a spy of a real OnConsoleStatusListener to verify lifecycle start()
        OnConsoleStatusListener realListener = new OnConsoleStatusListener();
        OnConsoleStatusListener listenerSpy = Mockito.spy(realListener);

        // Act: invoke the helper method
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listenerSpy);

        // Assert: the listener should be added to the StatusManager
        verify(mockStatusManager, times(1)).add(listenerSpy);

        // Assert: the listener (which implements LifeCycle) should be started
        verify(listenerSpy, times(1)).start();

        // No other interactions should have occurred
        verifyNoMoreInteractions(mockContext, mockStatusManager, listenerSpy);
    }
}
