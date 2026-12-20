package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextAwareImpl_addError_10_SBTest {

    @Test
    public void testAddError() {
        // Arrange
        String testMessage = "Something went wrong";
        Object origin = new Object(); // the origin that ContextAwareImpl should store

        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the ContextAwareImpl instance with the origin and inject the mocked context
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, origin);
        // The constructor already stores the context, but calling setContext again is harmless
        contextAware.setContext(mockContext);

        // Act
        contextAware.addError(testMessage);

        // Assert
        // Capture the Status object that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("Status should not be null", capturedStatus);
        assertThat("Status should be an instance of ErrorStatus", capturedStatus, instanceOf(ErrorStatus.class));
        assertEquals("Message should match the one passed to addError", testMessage, capturedStatus.getMessage());
        assertSame("Origin of the status should be the same object supplied to ContextAwareImpl",
                origin, capturedStatus.getOrigin());
    }
}
