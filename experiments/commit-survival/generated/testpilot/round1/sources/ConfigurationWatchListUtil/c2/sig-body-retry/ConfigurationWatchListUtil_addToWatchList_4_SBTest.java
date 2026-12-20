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
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_addToWatchList_4_SBTest {

    @Test
    public void testAddToWatchList() throws Exception {
        // Mocks
        Context context = mock(Context.class);
        StatusManager statusManager = mock(StatusManager.class);
        when(context.getStatusManager()).thenReturn(statusManager);

        ConfigurationWatchList watchList = mock(ConfigurationWatchList.class);
        // First call returns a non‑null watch list, second call returns null
        when(context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
                .thenReturn(watchList)   // for first URL
                .thenReturn(null);       // for second URL

        // URLs to be used
        URL url1 = new URL("file:/tmp/config1.xml");
        URL url2 = new URL("file:/tmp/config2.xml");

        // ---- First invocation: watch list present ----
        ConfigurationWatchListUtil.addToWatchList(context, url1);
        // Verify that the watch list was asked to watch the URL
        verify(watchList, times(1)).addToWatchList(url1);
        // Verify an InfoStatus was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(statusManager, times(1)).add(statusCaptor.capture());
        Status firstStatus = statusCaptor.getValue();
        assertThat(firstStatus, instanceOf(InfoStatus.class));
        assertThat(firstStatus.getMessage(),
                containsString("Adding [" + url1 + "] to configuration watch list."));

        // Reset interactions for the second part
        reset(statusManager, watchList);
        // ---- Second invocation: watch list is null ----
        ConfigurationWatchListUtil.addToWatchList(context, url2);
        // No interaction with watch list (it is null)
        verifyNoInteractions(watchList);
        // Verify a WarnStatus was added
        verify(statusManager, times(1)).add(statusCaptor.capture());
        Status secondStatus = statusCaptor.getValue();
        assertThat(secondStatus, instanceOf(WarnStatus.class));
        assertThat(secondStatus.getMessage(),
                containsString("Null ConfigurationWatchList. Cannot add " + url2));
    }
}
