package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusUtil_addInfo_4_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: mock the Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);

        // Create the StatusUtil instance under test
        StatusUtil statusUtil = new StatusUtil(mockContext);
        String testMessage = "sample info";

        // Act: invoke the method under test
        statusUtil.addInfo(this, testMessage);

        // Assert: verify that an InfoStatus with the correct data was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match the one supplied", testMessage, capturedStatus.getMessage());
        assertSame("Origin should be the caller object", this, capturedStatus.getOrigin());
    }
}
