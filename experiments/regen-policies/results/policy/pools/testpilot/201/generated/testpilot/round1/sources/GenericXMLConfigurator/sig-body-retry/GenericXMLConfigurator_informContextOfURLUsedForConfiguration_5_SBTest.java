package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.ConfigurationWatchList;   // corrected import
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import org.junit.Test;

import java.net.URL;

import static org.mockito.Mockito.*;

public class GenericXMLConfigurator_informContextOfURLUsedForConfiguration_5_SBTest {

    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        // Arrange: mock Context and ConfigurationWatchList
        Context mockContext = mock(Context.class);
        ConfigurationWatchList mockWatchList = mock(ConfigurationWatchList.class);

        // The Context should return the mock watch list when asked for the CONFIGURATION_WATCH_LIST key
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockWatchList);

        // Use a deterministic URL for verification
        URL testUrl = new URL("file:/tmp/logback-test.xml");

        // Act: invoke the method under test
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, testUrl);

        // Assert: verify that the watch list received the correct URL
        verify(mockWatchList, times(1)).setMainWatchURL(testUrl);
        // Also verify that no other interactions occurred on the watch list
        verifyNoMoreInteractions(mockWatchList);
    }
}
