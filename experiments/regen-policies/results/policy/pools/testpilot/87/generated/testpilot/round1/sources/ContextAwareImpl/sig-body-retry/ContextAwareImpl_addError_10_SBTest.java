package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addError_10_SBTest {

    @Test
    public void testAddError() {
        // Arrange: create the collaborators
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // The origin object that ContextAwareImpl should use when creating the Status
        Object origin = new Object();

        // Create the object under test using the required constructor
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, origin);

        // (Optional) set the context again – it will be the same mock we already passed
        contextAware.setContext(mockContext);

        String errorMessage = "Test error message";

        // Act: invoke the method under test
        contextAware.addError(errorMessage);

        // Assert: verify that an ErrorStatus with the correct message and origin was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Message should match the one supplied to addError", errorMessage, capturedStatus.getMessage());
        assertSame("Origin should be the object supplied to the constructor", origin, capturedStatus.getOrigin());
    }
}
