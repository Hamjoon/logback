package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusUtil_addWarn_5_STest {

    @Test
    public void testAddWarn() {
        // Arrange: mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Act: invoke the method under test
        String testMessage = "This is a warning";
        // addWarn is an instance method, so we need an instance of StatusUtil
        StatusUtil statusUtil = new StatusUtil();
        statusUtil.addWarn(mockContext, testMessage);

        // Assert: verify that a WarnStatus was added to the StatusManager
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        Mockito.verify(mockStatusManager).add(captor.capture());

        WarnStatus capturedStatus = captor.getValue();
        assertNotNull("WarnStatus should not be null", capturedStatus);
        assertEquals("Message should match the one supplied", testMessage, capturedStatus.getMessage());
        assertSame("Origin should be the caller (mockContext)", mockContext, capturedStatus.getOrigin());
    }
}
