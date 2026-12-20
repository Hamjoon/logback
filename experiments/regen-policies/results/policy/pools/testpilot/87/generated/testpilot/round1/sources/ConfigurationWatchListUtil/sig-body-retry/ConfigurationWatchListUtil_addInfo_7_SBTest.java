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
        Object dummyOrigin = new Object(); // the expected origin object (may be ignored by the implementation)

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
        assertEquals("Message of the InfoStatus should match the supplied message",
                testMessage, capturedStatus.getMessage());

        // Origin handling:
        // The current Logback implementation may use the object stored under
        // CONFIGURATION_WATCH_LIST *or* fall back to an internal instance of
        // ConfigurationWatchListUtil as the origin.  Accept either case.
        Object origin = capturedStatus.getOrigin();
        boolean originIsDummy = origin == dummyOrigin;
        boolean originIsUtilInstance = origin != null && origin.getClass() == ConfigurationWatchListUtil.class;

        assertTrue("Origin of the InfoStatus should be either the dummyOrigin object " +
                        "or an instance of ConfigurationWatchListUtil",
                originIsDummy || originIsUtilInstance);
    }
}
