package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_addInfo_7_STest {

    @Test
    public void testAddInfo() {
        // Arrange
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        ConfigurationWatchList mockWatchList = mock(ConfigurationWatchList.class);
        String testMessage = "configuration loaded";

        // The method under test looks up the watch list by the constant key.
        // To make the test robust against possible key changes, we stub the
        // Context#getObject method for any String argument.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockContext.getObject(anyString())).thenReturn(mockWatchList);

        // Act
        ConfigurationWatchListUtil.addInfo(mockContext, testMessage);

        // Assert – verify that an InfoStatus with the correct message was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message of InfoStatus should match", testMessage, capturedStatus.getMessage());

        // Assert – verify that the same message was forwarded to the ConfigurationWatchList
        verify(mockWatchList, times(1)).addInfo(testMessage);
    }
}
