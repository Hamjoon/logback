package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_addWarn_10_STest {

    @Test
    public void testAddWarn() {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        String warningMessage = "Test warning";

        // Act
        ConfigurationWatchListUtil.addWarn(mockContext, warningMessage);

        // Assert
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("Message should match the supplied warning", warningMessage, capturedStatus.getMessage());
        assertSame("Origin should be the provided context", mockContext, capturedStatus.getOrigin());
    }
}
