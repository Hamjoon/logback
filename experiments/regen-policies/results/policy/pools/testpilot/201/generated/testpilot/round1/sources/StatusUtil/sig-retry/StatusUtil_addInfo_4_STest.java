package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusUtil_addInfo_4_STest {

    @Test
    public void testAddInfo() {
        // Arrange: create a mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Act: invoke the (non‑static) method under test
        String testMessage = "test info message";
        StatusUtil statusUtil = new StatusUtil();          // <-- instantiate
        statusUtil.addInfo(mockContext, testMessage);      // <-- call instance method

        // Assert: verify that a Status was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match the one supplied", testMessage, capturedStatus.getMessage());
        assertSame("Origin of the status should be the caller (mockContext)", mockContext, capturedStatus.getOrigin());
    }
}
