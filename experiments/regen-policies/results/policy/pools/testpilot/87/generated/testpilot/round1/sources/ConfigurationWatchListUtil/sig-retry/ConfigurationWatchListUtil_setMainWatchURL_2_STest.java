package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.net.URL;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_setMainWatchURL_2_STest {

    @Test
    public void testSetMainWatchURL() throws Exception {
        // Arrange
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);
        // No watch list present initially
        Mockito.when(context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);

        URL url = new URL("file:/tmp/logback-test.xml");

        // Act
        ConfigurationWatchListUtil.setMainWatchURL(context, url);

        // Assert – a ConfigurationWatchList must have been created and stored in the context
        ArgumentCaptor<Object> putCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(context).putObject(Mockito.eq(CoreConstants.CONFIGURATION_WATCH_LIST), putCaptor.capture());
        Object stored = putCaptor.getValue();
        assertTrue("Stored object should be a ConfigurationWatchList", stored instanceof ConfigurationWatchList);
        ConfigurationWatchList watchList = (ConfigurationWatchList) stored;
        assertEquals("Main URL of the watch list must be the one we set", url, watchList.getMainURL());

        // The original implementation of ConfigurationWatchListUtil does not add a status
        // when the watch list is created for the first time. Therefore we only verify that
        // no unexpected interactions occurred with the StatusManager.
        Mockito.verifyNoInteractions(statusManager);
    }
}
