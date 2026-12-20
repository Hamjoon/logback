package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.anyString;

public class ConfigurationWatchListUtil_addStatus_6_STest {

    @Test
    public void testAddStatus() {
        // Arrange
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        ConfigurationWatchList mockWatchList = mock(ConfigurationWatchList.class);
        Status mockStatus = mock(Status.class);

        // Context should return the mocked StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Return the mocked ConfigurationWatchList for any key (covers possible constant differences)
        when(mockContext.getObject(anyString())).thenReturn(mockWatchList);

        // Act
        ConfigurationWatchListUtil.addStatus(mockContext, mockStatus);

        // Assert
        // Verify that the status was added to the StatusManager
        verify(mockStatusManager, times(1)).add(mockStatus);
        // Verify that the status was added to the ConfigurationWatchList
        verify(mockWatchList, times(1)).addStatus(mockStatus);
        // No other interactions should have occurred
        verifyNoMoreInteractions(mockStatusManager, mockWatchList);
    }
}
