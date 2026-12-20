package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_addStatus_6_STest {

    @Test
    public void testAddStatus() {
        // Arrange
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        ConfigurationWatchList mockWatchList = mock(ConfigurationWatchList.class);

        // The utility may look up the watch list using either the constant key
        // or the fully‑qualified class name, so we stub both possibilities.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockWatchList);
        when(mockContext.getObject(ConfigurationWatchList.class.getName())).thenReturn(mockWatchList);

        Status testStatus = new InfoStatus("test message", null);

        // Act
        ConfigurationWatchListUtil.addStatus(mockContext, testStatus);

        // Assert
        // Verify that the status was added to the StatusManager
        verify(mockStatusManager, times(1)).add(testStatus);
        // Verify that the status was added to the ConfigurationWatchList
        verify(mockWatchList, times(1)).addStatus(testStatus);
    }
}
