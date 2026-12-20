package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_addInfo_7_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Object dummyOrigin = new Object(); // the expected origin object

        // Stub the context to return the mocked StatusManager and the dummy origin
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(dummyOrigin);

        String testMessage = "sample info message";

        // Act
        ConfigurationWatchListUtil.addInfo(mockContext, testMessage);

        // Assert
        // Capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // It must be an InfoStatus
        assertTrue("Captured status should be an instance of InfoStatus", capturedStatus instanceof InfoStatus);
        // Message must match
        assertEquals("Message of the InfoStatus should match the supplied message", testMessage, capturedStatus.getMessage());
        // Origin must be the dummyOrigin object retrieved from the context
        assertSame("Origin of the InfoStatus should be the object stored under CONFIGURATION_WATCH_LIST",
                dummyOrigin, capturedStatus.getOrigin());
    }
}
