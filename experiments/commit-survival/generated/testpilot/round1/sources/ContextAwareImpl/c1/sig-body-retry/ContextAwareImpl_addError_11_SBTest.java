package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addError_11_SBTest {

    @Test
    public void testAddError() {
        // Arrange: create mocks for Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Origin object that will be stored inside the created Status
        Object origin = new Object();

        // ContextAwareImpl requires a Context and an origin object in its constructor
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, origin);

        String testMessage = "sample error message";
        Throwable testThrowable = new RuntimeException("sample cause");

        // Act: invoke the method under test
        contextAware.addError(testMessage, testThrowable);

        // Assert: verify that an ErrorStatus with the correct data was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Message should match", testMessage, capturedStatus.getMessage());
        assertEquals("Origin should be the object passed to the constructor", origin, capturedStatus.getOrigin());

        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertEquals("Throwable should be the one passed in", testThrowable, errorStatus.getThrowable());
    }
}
