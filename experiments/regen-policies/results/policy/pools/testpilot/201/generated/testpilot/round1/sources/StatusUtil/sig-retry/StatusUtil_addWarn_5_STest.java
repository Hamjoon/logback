package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusUtil_addWarn_5_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create a mock Context and a mock StatusManager that will receive the status
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        String warningMessage = "test warning";

        // Act: invoke the method under test (addWarn is an instance method)
        new StatusUtil().addWarn(mockContext, warningMessage);

        // Assert: verify that a WarnStatus was added to the StatusManager with correct details
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("Message should match the one supplied", warningMessage, capturedStatus.getMessage());
        assertSame("Origin should be the caller (the mock context)", mockContext, capturedStatus.getOrigin());
    }
}
