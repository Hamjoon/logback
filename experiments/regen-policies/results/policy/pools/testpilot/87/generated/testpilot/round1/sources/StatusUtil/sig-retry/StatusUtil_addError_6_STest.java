package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusUtil_addError_6_STest {

    @Test
    public void testAddError() {
        // Arrange: mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockManager);

        String expectedMessage = "Something went wrong";
        RuntimeException expectedThrowable = new RuntimeException("Root cause");

        // Act: invoke the method under test using an instance of StatusUtil
        StatusUtil statusUtil = new StatusUtil();
        statusUtil.addError(mockContext, expectedMessage, expectedThrowable);

        // Assert: verify that a Status was added to the manager with the correct properties
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Message should match", expectedMessage, capturedStatus.getMessage());
        assertEquals("Throwable should match", expectedThrowable, capturedStatus.getThrowable());
        assertEquals("Origin should be the caller (the mock context)", mockContext, capturedStatus.getOrigin());
    }
}
