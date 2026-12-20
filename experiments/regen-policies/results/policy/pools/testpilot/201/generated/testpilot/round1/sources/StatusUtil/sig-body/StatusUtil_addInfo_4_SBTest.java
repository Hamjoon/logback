package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusUtil_addInfo_4_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the StatusUtil instance under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Define caller and message
        Object caller = new Object();
        String message = "Test info message";

        // Act: invoke the method under test
        statusUtil.addInfo(caller, message);

        // Assert: verify that a Status was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        InfoStatus infoStatus = (InfoStatus) capturedStatus;

        assertEquals("Message should match the one supplied", message, infoStatus.getMessage());
        assertSame("Caller (origin) should be the same object supplied", caller, infoStatus.getOrigin());
    }
}
