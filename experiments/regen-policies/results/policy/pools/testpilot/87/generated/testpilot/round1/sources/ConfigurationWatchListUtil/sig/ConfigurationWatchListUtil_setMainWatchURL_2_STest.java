package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.net.URL;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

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

        // Assert – an InfoStatus with the expected message must have been added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(statusManager).add(statusCaptor.capture());
        Status status = statusCaptor.getValue();
        assertThat(status, instanceOf(InfoStatus.class));
        String expectedMessagePart = "Setting main watch URL to [" + url + "]";
        assertThat(status.getMessage(), containsString(expectedMessagePart));
    }
}
