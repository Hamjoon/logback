package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_addError_10_STest {

    @Test
    public void testAddError() {
        // Arrange: create mocks for Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the object under test using the constructor that accepts Context and origin
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, this);
        // (optional) ensure the context is set – the constructor already does this
        contextAware.setContext(mockContext);

        // Act: invoke the method under test
        String errorMessage = "Something went wrong";
        contextAware.addError(errorMessage);

        // Assert: verify that a status was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Error message should match", errorMessage, capturedStatus.getMessage());
        assertSame("Origin of the status should be the ContextAwareImpl instance", contextAware, capturedStatus.getOrigin());
    }
}
