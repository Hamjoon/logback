package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.net.URL;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_getMainWatchURL_3_STest {

    @Test
    public void testGetMainWatchURL() throws Exception {
        // Arrange
        Context mockContext = mock(Context.class);
        ConfigurationWatchList mockWatchList = mock(ConfigurationWatchList.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        URL expectedUrl = new URL("file:/tmp/logback-test.xml");

        // Context returns the watch list and a status manager
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockWatchList);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Watch list returns the main URL
        when(mockWatchList.getMainURL()).thenReturn(expectedUrl);

        // Act
        URL actualUrl = ConfigurationWatchListUtil.getMainWatchURL(mockContext);

        // Assert URL is the one supplied by the watch list
        assertEquals("The returned URL should match the watch list's main URL", expectedUrl, actualUrl);

        // Capture the status that was added to the status manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        // It should be an InfoStatus containing the URL string
        assertTrue("The status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertThat("InfoStatus message should contain the URL",
                capturedStatus.getMessage(), org.hamcrest.Matchers.containsString(expectedUrl.toString()));
    }
}
