package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_setContext_2_STest {

    @Test
    public void testSetContext() {
        // Arrange: create mocks for Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Act: create the object under test using the available constructor
        // The constructor requires a Context and an origin object.
        // We pass a temporary placeholder for the origin and then replace it with the
        // actual instance (impl) via the setOrigin method.
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, new Object());
        impl.setOrigin(impl); // ensure the origin is the impl itself

        // Assert: the context is stored correctly
        assertSame("Context should be stored inside the impl", mockContext, impl.getContext());

        // Use the impl to add an info status – this should be delegated to the mock StatusManager
        String testMessage = "test info message";
        impl.addInfo(testMessage);

        // Capture the Status object that was passed to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message of the captured status should match", testMessage, capturedStatus.getMessage());
        assertSame("Origin of the status should be the ContextAwareImpl instance", impl, capturedStatus.getOrigin());
    }
}
