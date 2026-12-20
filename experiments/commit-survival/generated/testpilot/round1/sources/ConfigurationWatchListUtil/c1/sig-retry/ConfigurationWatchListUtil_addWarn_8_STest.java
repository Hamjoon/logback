package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_addWarn_8_STest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Act: invoke the method under test
        String testMessage = "test warning message";
        ConfigurationWatchListUtil.addWarn(mockContext, testMessage);

        // Assert: verify that a WarnStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("Message should match the one supplied", testMessage, capturedStatus.getMessage());

        // The origin is stored as a Class object (ConfigurationWatchListUtil.class)
        assertTrue("Origin should be a Class object", capturedStatus.getOrigin() instanceof Class);
        assertEquals("Origin should be ConfigurationWatchListUtil class",
                ConfigurationWatchListUtil.class,
                capturedStatus.getOrigin());

        assertEquals("Level should be WARN", Status.WARN, capturedStatus.getLevel());
    }
}
