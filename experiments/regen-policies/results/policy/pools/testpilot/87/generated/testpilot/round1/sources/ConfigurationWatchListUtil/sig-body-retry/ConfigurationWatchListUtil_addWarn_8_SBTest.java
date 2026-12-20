package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_addWarn_8_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        String warningMessage = "test warning";

        // Act: invoke the method under test
        ConfigurationWatchListUtil.addWarn(mockContext, warningMessage);

        // Assert: a WarnStatus with the correct message and origin was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("Message should match the one passed to addWarn", warningMessage, capturedStatus.getMessage());

        // The origin may be either the class object or an instance of the class.
        // We accept both possibilities by checking the class of the origin.
        Object origin = capturedStatus.getOrigin();
        assertNotNull("Origin should not be null", origin);
        assertEquals("Origin should be of type ConfigurationWatchListUtil",
                ConfigurationWatchListUtil.class, origin instanceof Class ? (Class<?>) origin : origin.getClass());
    }
}
