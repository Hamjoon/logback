package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_getMainWatchURL_4_STest {

    @Test
    public void testGetMainWatchURL() throws Exception {
        // Arrange
        Context mockContext = mock(Context.class);
        ConfigurationWatchList mockCwl = mock(ConfigurationWatchList.class);
        StatusManager mockStatusManager = mock(StatusManager.class);

        URL expectedUrl = new URL("file:/tmp/logback-test.xml");

        // Context should return the mock ConfigurationWatchList under the proper key
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockCwl);
        // Context should also provide a StatusManager (used internally for logging)
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // The mock ConfigurationWatchList returns the expected URL
        when(mockCwl.getMainURL()).thenReturn(expectedUrl);

        // Act
        URL actualUrl = ConfigurationWatchListUtil.getMainWatchURL(mockContext);

        // Assert
        assertEquals("The URL returned by getMainWatchURL should be the one supplied by ConfigurationWatchList",
                expectedUrl, actualUrl);

        // Verify that no warning or info statuses were added to the StatusManager
        verify(mockStatusManager, never()).add(Mockito.<Status>any());
    }
}
