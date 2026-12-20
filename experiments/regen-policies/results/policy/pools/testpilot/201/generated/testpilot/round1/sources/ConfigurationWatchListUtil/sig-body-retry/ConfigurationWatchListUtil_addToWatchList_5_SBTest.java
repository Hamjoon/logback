package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.File;
import java.net.URL;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_addToWatchList_5_SBTest {

    @Test
    public void testAddToWatchList() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        URL url = new URL("file:/tmp/test.xml");

        Context context = mock(Context.class);
        StatusManager statusManager = mock(StatusManager.class);
        when(context.getStatusManager()).thenReturn(statusManager);

        // No watch list present initially
        when(context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);

        // Capture the watch list that the util puts into the context
        ArgumentCaptor<Object> watchListCaptor = ArgumentCaptor.forClass(Object.class);
        doNothing().when(context).putObject(eq(CoreConstants.CONFIGURATION_WATCH_LIST), watchListCaptor.capture());

        // ------------------------------------------------------------
        // Act – first addition (creates a new watch list)
        // ------------------------------------------------------------
        ConfigurationWatchListUtil.addToWatchList(context, url);

        // ------------------------------------------------------------
        // Assert – a new watch list was created and stored
        // ------------------------------------------------------------
        verify(context, times(1)).putObject(eq(CoreConstants.CONFIGURATION_WATCH_LIST), any());
        Object stored = watchListCaptor.getValue();
        assertTrue("Stored object should be a ConfigurationWatchList", stored instanceof ConfigurationWatchList);
        ConfigurationWatchList watchList = (ConfigurationWatchList) stored;

        // URL must be present in the watch list (the list holds Files)
        List<File> files = watchList.getCopyOfFileWatchList();
        assertThat("Watch list should contain the added URL",
                files, hasItem(new File(url.getFile())));

        // An InfoStatus must have been added to the StatusManager
        verify(statusManager, times(1)).add(argThat((Status s) ->
                s instanceof InfoStatus && s.getMessage().contains(url.toString())));

        // ------------------------------------------------------------
        // Arrange – simulate that the context already holds the watch list
        // ------------------------------------------------------------
        when(context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(watchList);
        // Reset interactions on the status manager for the second call
        reset(statusManager);
        when(context.getStatusManager()).thenReturn(statusManager);

        // ------------------------------------------------------------
        // Act – second addition (duplicate URL)
        // ------------------------------------------------------------
        ConfigurationWatchListUtil.addToWatchList(context, url);

        // ------------------------------------------------------------
        // Assert – duplicate is not added again and a WarnStatus is emitted
        // ------------------------------------------------------------
        assertEquals("Duplicate URL should not increase the watch list size", 1, watchList.getCopyOfFileWatchList().size());

        verify(statusManager, times(1)).add(argThat((Status s) ->
                s instanceof WarnStatus && s.getMessage().contains(url.toString())));
    }
}
