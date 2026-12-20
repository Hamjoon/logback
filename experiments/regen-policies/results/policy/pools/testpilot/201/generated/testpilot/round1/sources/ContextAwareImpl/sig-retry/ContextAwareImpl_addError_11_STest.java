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
        // Arrange
        String msg = "test error message";
        RuntimeException ex = new RuntimeException("boom");

        // Mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Origin object that will be stored in the generated ErrorStatus
        Object origin = new Object();

        // Instance under test – use the constructor that requires Context and origin
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);

        // Act
        impl.addError(msg, ex);

        // Assert – capture the Status passed to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", captured instanceof ErrorStatus);

        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals("Message should be preserved", msg, errorStatus.getMessage());
        assertSame("Throwable should be the same instance", ex, errorStatus.getThrowable());
        assertSame("Origin should be the object supplied to the constructor", origin, errorStatus.getOrigin());
    }
}
