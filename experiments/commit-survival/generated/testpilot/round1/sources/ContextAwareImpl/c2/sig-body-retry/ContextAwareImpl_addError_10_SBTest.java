package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_addError_10_SBTest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the ContextAwareImpl instance with a known origin name
        String originName = "myOrigin";
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, originName);

        // Act: invoke the method under test
        String errorMessage = "test error message";
        contextAware.addError(errorMessage);

        // Assert: verify that an ErrorStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Error message should match", errorMessage, capturedStatus.getMessage());

        // In the current Logback implementation the origin stored in the status is the
        // name supplied to ContextAwareImpl (a String), not the ContextAwareImpl instance.
        assertEquals("Origin of the status should be the supplied name", originName, capturedStatus.getOrigin());
    }
}
