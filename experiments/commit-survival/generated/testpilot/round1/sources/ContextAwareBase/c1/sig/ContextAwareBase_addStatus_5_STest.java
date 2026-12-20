package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareBase_addStatus_5_STest {

    @Test
    public void testAddStatus() {
        // Arrange: create a ContextAwareBase instance and mock collaborators
        ContextAwareBase base = new ContextAwareBase();

        // Mock StatusManager that will receive the status
        StatusManager mockStatusManager = mock(StatusManager.class);

        // Mock Context that returns the mocked StatusManager
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Inject the mock Context into the base instance
        base.setContext(mockContext);

        // Create a concrete Status instance
        Status status = new InfoStatus("test message", base);

        // Act: add the status
        base.addStatus(status);

        // Assert: verify that the status was delegated to the StatusManager
        verify(mockStatusManager, times(1)).add(status);

        // Additionally, ensure no other interactions occurred
        verifyNoMoreInteractions(mockStatusManager);
    }
}
