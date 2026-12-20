package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_addError_11_SBTest {

    @Test
    public void testAddError() {
        // Arrange
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        String origin = "my.test.Origin";
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, origin);

        String errorMessage = "Something went wrong";
        RuntimeException cause = new RuntimeException("Root cause");

        // Act
        contextAware.addError(errorMessage, cause);

        // Assert
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", captured instanceof ErrorStatus);
        assertEquals("Message should match", errorMessage, captured.getMessage());
        assertEquals("Origin should match", origin, captured.getOrigin());

        // The throwable is stored inside ErrorStatus; we need to cast to access it
        Throwable capturedThrowable = ((ErrorStatus) captured).getThrowable();
        assertSame("Throwable should be the same instance passed in", cause, capturedThrowable);
    }
}
