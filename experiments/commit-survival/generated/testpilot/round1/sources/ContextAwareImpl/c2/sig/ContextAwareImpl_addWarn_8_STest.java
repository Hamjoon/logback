package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_addWarn_8_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create a ContextAwareImpl and inject mocks
        ContextAwareImpl contextAware = new ContextAwareImpl();

        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);

        contextAware.setContext(mockContext);
        contextAware.setStatusManager(mockStatusManager);

        String warningMessage = "test warning";

        // Act: invoke the method under test
        contextAware.addWarn(warningMessage);

        // Assert: verify that a WarnStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("Message should match the one passed to addWarn", warningMessage, capturedStatus.getMessage());
        assertSame("Origin of the status should be the ContextAwareImpl instance", contextAware, capturedStatus.getOrigin());
    }
}
