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

import java.net.URL;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_addToWatchList_4_SBTest {

    @Test
    public void testAddToWatchList() throws Exception {
        // --------------------------------------------------------------------
        // 1) When the ConfigurationWatchList is null we expect a WarnStatus.
        // --------------------------------------------------------------------
        Context ctxNull = mock(Context.class);
        StatusManager smNull = mock(StatusManager.class);
        when(ctxNull.getStatusManager()).thenReturn(smNull);
        // Simulate missing watch list in the context
        when(ctxNull.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);

        URL url = new URL("file:/tmp/config.xml");
        ConfigurationWatchListUtil.addToWatchList(ctxNull, url);

        // Capture the status that was added
        ArgumentCaptor<Status> warnCaptor = ArgumentCaptor.forClass(Status.class);
        verify(smNull, times(1)).add(warnCaptor.capture());
        Status warnStatus = warnCaptor.getValue();
        assertThat(warnStatus, instanceOf(WarnStatus.class));
        assertThat(warnStatus.getMessage(),
                containsString("Null ConfigurationWatchList. Cannot add " + url));

        // --------------------------------------------------------------------
        // 2) When a ConfigurationWatchList is present we expect an InfoStatus
        //    and the URL to be added to the watch list.
        // --------------------------------------------------------------------
        Context ctxOk = mock(Context.class);
        StatusManager smOk = mock(StatusManager.class);
        when(ctxOk.getStatusManager()).thenReturn(smOk);

        ConfigurationWatchList mockCwl = mock(ConfigurationWatchList.class);
        when(ctxOk.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockCwl);

        ConfigurationWatchListUtil.addToWatchList(ctxOk, url);

        // Verify that an InfoStatus was added
        ArgumentCaptor<Status> infoCaptor = ArgumentCaptor.forClass(Status.class);
        verify(smOk, times(1)).add(infoCaptor.capture());
        Status infoStatus = infoCaptor.getValue();
        assertThat(infoStatus, instanceOf(InfoStatus.class));
        assertThat(infoStatus.getMessage(),
                containsString("Adding [" + url + "] to configuration watch list."));

        // Verify that the URL was added to the watch list
        verify(mockCwl, times(1)).addToWatchList(url);
    }
}
