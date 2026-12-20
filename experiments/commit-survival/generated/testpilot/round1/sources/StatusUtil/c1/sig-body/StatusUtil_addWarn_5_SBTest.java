package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusUtil_addWarn_5_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // The object that will act as the caller
        Object caller = new Object();

        // Create the StatusUtil under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Act: invoke the method under test
        String testMessage = "warn message";
        statusUtil.addWarn(caller, testMessage);

        // Assert: verify that a WarnStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        WarnStatus warnStatus = (WarnStatus) capturedStatus;

        assertEquals("Message should match the one supplied", testMessage, warnStatus.getMessage());
        assertSame("Caller should be the same object supplied", caller, warnStatus.getOrigin());
    }
}
