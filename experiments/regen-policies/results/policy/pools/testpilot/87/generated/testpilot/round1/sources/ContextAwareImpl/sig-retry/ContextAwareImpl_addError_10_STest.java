package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_addError_10_STest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Origin object that will be stored in the created Status
        Object origin = new Object();

        // Create the object under test using the constructor that requires Context and origin
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, origin);

        // Act: invoke the method under test
        String testMessage = "test error message";
        contextAware.addError(testMessage);

        // Assert: verify that a status was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // It must be an ErrorStatus with the correct message and origin
        assertThat(capturedStatus, instanceOf(ErrorStatus.class));
        assertEquals(testMessage, capturedStatus.getMessage());
        assertEquals(Status.ERROR, capturedStatus.getLevel());
        assertSame(origin, capturedStatus.getOrigin());
    }
}
