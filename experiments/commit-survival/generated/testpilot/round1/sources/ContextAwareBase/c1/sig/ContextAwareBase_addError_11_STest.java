package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareBase_addError_11_STest {

    @Test
    public void testAddError() {
        // Arrange: create a concrete instance of ContextAwareBase (anonymous subclass)
        ContextAwareBase subject = new ContextAwareBase() {};

        // Mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Inject the mocked context into the subject
        subject.setContext(mockContext);

        // Prepare test data
        String testMessage = "Something went wrong";
        RuntimeException testException = new RuntimeException("Root cause");

        // Act: invoke the method under test
        subject.addError(testMessage, testException);

        // Assert: verify that a status was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Message should match", testMessage, capturedStatus.getMessage());
        assertSame("Throwable should be the same instance", testException, capturedStatus.getThrowable());
        // The origin of the status should be the subject itself
        assertEquals("Origin should be the subject", subject, capturedStatus.getOrigin());
    }
}
