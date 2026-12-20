package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusUtil_addError_6_SBTest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the utility under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Define caller, message and throwable
        Object caller = new Object();
        String message = "sample error message";
        Throwable throwable = new RuntimeException("boom");

        // Act: invoke the method under test
        statusUtil.addError(caller, message, throwable);

        // Assert: verify that an ErrorStatus was added with the correct data
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);

        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertEquals("Message should match", message, errorStatus.getMessage());
        assertSame("Caller (origin) should be the same object", caller, errorStatus.getOrigin());
        assertSame("Throwable should be the same instance", throwable, errorStatus.getThrowable());
    }
}
