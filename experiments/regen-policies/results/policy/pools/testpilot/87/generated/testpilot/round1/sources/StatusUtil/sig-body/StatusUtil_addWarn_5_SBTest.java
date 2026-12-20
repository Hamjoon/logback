package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusUtil_addWarn_5_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the utility under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Define a caller and a warning message
        Object caller = new Object();
        String warningMessage = "Test warning message";

        // Act: invoke the method under test
        statusUtil.addWarn(caller, warningMessage);

        // Assert: verify that a WarnStatus was added with the correct data
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        Mockito.verify(mockStatusManager).add(captor.capture());

        WarnStatus capturedStatus = captor.getValue();
        assertNotNull("WarnStatus should not be null", capturedStatus);
        assertEquals("Message should match", warningMessage, capturedStatus.getMessage());
        assertSame("Caller (origin) should be the same object", caller, capturedStatus.getOrigin());
    }
}
