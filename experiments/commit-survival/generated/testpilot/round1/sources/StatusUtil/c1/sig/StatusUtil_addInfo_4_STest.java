package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusUtil_addInfo_4_STest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the StatusUtil instance under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Define a caller object and a test message
        Object caller = new Object();
        String testMessage = "sample info message";

        // Act: invoke the method under test
        statusUtil.addInfo(caller, testMessage);

        // Assert: verify that a InfoStatus was added to the StatusManager
        ArgumentCaptor<InfoStatus> captor = ArgumentCaptor.forClass(InfoStatus.class);
        Mockito.verify(mockStatusManager).add(captor.capture());

        InfoStatus capturedStatus = captor.getValue();
        assertNotNull("InfoStatus should not be null", capturedStatus);
        assertEquals("Message should match the one supplied", testMessage, capturedStatus.getMessage());
        assertSame("Caller should be set as the origin of the status", caller, capturedStatus.getOrigin());
    }
}
