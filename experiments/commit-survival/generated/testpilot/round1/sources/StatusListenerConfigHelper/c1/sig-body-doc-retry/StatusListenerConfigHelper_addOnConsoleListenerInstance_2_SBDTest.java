package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_SBDTest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Listener that will be successfully added (add returns true)
        OnConsoleStatusListener successfulListener = mock(OnConsoleStatusListener.class);
        when(mockStatusManager.add(successfulListener)).thenReturn(true);

        // Listener that will NOT be added (add returns false)
        OnConsoleStatusListener failingListener = mock(OnConsoleStatusListener.class);
        when(mockStatusManager.add(failingListener)).thenReturn(false);

        // Act: invoke the helper method for both listeners
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, successfulListener);
        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, failingListener);

        // Assert: successfulListener should have context set, be added, and started
        verify(successfulListener, times(1)).setContext(mockContext);
        verify(mockStatusManager, times(1)).add(successfulListener);
        verify(successfulListener, times(1)).start();

        // Assert: failingListener should have context set and be added, but NOT started
        verify(failingListener, times(1)).setContext(mockContext);
        verify(mockStatusManager, times(1)).add(failingListener);
        verify(failingListener, never()).start();

        // Verify the expected interaction with the context (getStatusManager called twice)
        verify(mockContext, times(2)).getStatusManager();

        // Verify no other interactions occurred (exclude mockContext from this check)
        verifyNoMoreInteractions(successfulListener, failingListener, mockStatusManager);
    }
}
