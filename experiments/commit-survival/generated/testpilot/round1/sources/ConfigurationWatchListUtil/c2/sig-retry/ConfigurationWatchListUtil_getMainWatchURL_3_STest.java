package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_getMainWatchURL_3_STest {

    @Test
    public void testGetMainWatchURL() throws Exception {
        // Arrange
        Context mockContext = mock(Context.class);
        ConfigurationWatchList mockWatchList = mock(ConfigurationWatchList.class);
        URL expectedUrl = new URL("file:/tmp/logback-test.xml");

        // Context returns the watch list
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockWatchList);
        // Watch list returns the main URL
        when(mockWatchList.getMainURL()).thenReturn(expectedUrl);

        // Act
        URL actualUrl = ConfigurationWatchListUtil.getMainWatchURL(mockContext);

        // Assert URL is the one supplied by the watch list
        assertEquals("The returned URL should match the watch list's main URL", expectedUrl, actualUrl);
    }
}
