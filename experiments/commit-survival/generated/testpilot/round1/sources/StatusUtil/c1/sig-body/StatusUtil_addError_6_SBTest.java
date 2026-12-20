package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * Test for {@link StatusUtil#addError(Object, String, Throwable)}.
 */
public class StatusUtil_addError_6_SBTest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the utility under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Test data
        Object caller = new Object();
        String message = "sample error message";
        Throwable throwable = new IllegalArgumentException("illegal argument");

        // Act: invoke the method under test
        statusUtil.addError(caller, message, throwable);

        // Assert: verify that an ErrorStatus with the correct data was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);

        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertEquals("Message should match", message, errorStatus.getMessage());
        assertEquals("Caller (origin) should match", caller, errorStatus.getOrigin());
        assertEquals("Throwable should match", throwable, errorStatus.getThrowable());
    }
}
