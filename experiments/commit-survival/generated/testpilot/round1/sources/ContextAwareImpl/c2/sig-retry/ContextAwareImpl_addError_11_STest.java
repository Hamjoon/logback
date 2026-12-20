package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_addError_11_STest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Dummy origin object required by the ContextAwareImpl constructor
        Object dummyOrigin = new Object();

        // Instance under test – use the constructor that accepts Context and origin
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, dummyOrigin);

        // The error to be logged
        RuntimeException cause = new RuntimeException("boom");

        // Act: invoke the method under test
        impl.addError("test error message", cause);

        // Assert: verify that a single ErrorStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", captured instanceof ErrorStatus);
        assertEquals("Message should match", "test error message", captured.getMessage());
        assertSame("Throwable should be the same instance", cause, captured.getThrowable());
        assertSame("Origin should be the dummy origin object", dummyOrigin, captured.getOrigin());
    }
}
