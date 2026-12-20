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
import org.mockito.Mockito;

import java.net.URL;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_addToWatchList_4_SBTest {

    @Test
    public void testAddToWatchList() throws Exception {
        // ---------- Scenario 1: non‑null ConfigurationWatchList ----------
        URL url1 = new URL("file:/tmp/config1.xml");

        Context ctxWithCwl = Mockito.mock(Context.class);
        StatusManager smWithCwl = Mockito.mock(StatusManager.class);
        ConfigurationWatchList cwl = Mockito.mock(ConfigurationWatchList.class);

        Mockito.when(ctxWithCwl.getStatusManager()).thenReturn(smWithCwl);
        Mockito.when(ctxWithCwl.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(cwl);

        ConfigurationWatchListUtil.addToWatchList(ctxWithCwl, url1);

        // verify that the watch list was updated
        Mockito.verify(cwl, Mockito.times(1)).addToWatchList(url1);

        // capture the status that was added
        ArgumentCaptor<Status> captor1 = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(smWithCwl, Mockito.times(1)).add(captor1.capture());
        Status status1 = captor1.getValue();

        assertTrue("Expected an InfoStatus", status1 instanceof InfoStatus);
        assertThat(status1.getMessage(), containsString("Adding [" + url1 + "] to configuration watch list."));

        // ---------- Scenario 2: null ConfigurationWatchList ----------
        URL url2 = new URL("file:/tmp/config2.xml");

        Context ctxWithoutCwl = Mockito.mock(Context.class);
        StatusManager smWithoutCwl = Mockito.mock(StatusManager.class);

        Mockito.when(ctxWithoutCwl.getStatusManager()).thenReturn(smWithoutCwl);
        Mockito.when(ctxWithoutCwl.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);

        ConfigurationWatchListUtil.addToWatchList(ctxWithoutCwl, url2);

        // capture the warning status
        ArgumentCaptor<Status> captor2 = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(smWithoutCwl, Mockito.times(1)).add(captor2.capture());
        Status status2 = captor2.getValue();

        assertTrue("Expected a WarnStatus", status2 instanceof WarnStatus);
        assertThat(status2.getMessage(), containsString("Null ConfigurationWatchList. Cannot add " + url2));
    }
}
