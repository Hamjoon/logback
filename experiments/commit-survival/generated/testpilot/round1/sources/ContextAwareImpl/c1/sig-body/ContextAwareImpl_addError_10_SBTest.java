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

        // Use the test instance itself as the origin object
        Object origin = this;

        // Create the ContextAwareImpl under test
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, origin);

        // Act: invoke the method under test
        String testMessage = "Something went wrong";
        contextAware.addError(testMessage);

        // Assert: verify that a single ErrorStatus was added with correct data
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Message should match the one passed to addError", testMessage, capturedStatus.getMessage());
        assertSame("Origin should be the object supplied to ContextAwareImpl", origin, capturedStatus.getOrigin());
    }
}
