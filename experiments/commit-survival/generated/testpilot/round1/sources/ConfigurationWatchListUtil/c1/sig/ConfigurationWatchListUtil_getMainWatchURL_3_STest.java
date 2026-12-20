package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_getMainWatchURL_3_STest {

    @Test
    public void testGetMainWatchURL() throws Exception {
        // -------------------------------------------------
        // Positive scenario – a ConfigurationWatchList is present
        // -------------------------------------------------
        Context ctxWithWatch = Mockito.mock(Context.class);
        ConfigurationWatchList watchList = Mockito.mock(ConfigurationWatchList.class);
        StatusManager smPositive = Mockito.mock(StatusManager.class);

        URL expectedUrl = new URL("file:/tmp/config.xml");

        Mockito.when(ctxWithWatch.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(watchList);
        Mockito.when(ctxWithWatch.getStatusManager()).thenReturn(smPositive);
        Mockito.when(watchList.getMainURL()).thenReturn(expectedUrl);

        URL actualUrl = ConfigurationWatchListUtil.getMainWatchURL(ctxWithWatch);
        assertEquals("The returned URL should be the one supplied by the watch list", expectedUrl, actualUrl);
        // No status should be added in the happy path
        Mockito.verify(smPositive, Mockito.never()).add(Mockito.any(Status.class));

        // -------------------------------------------------
        // Negative scenario – no ConfigurationWatchList in the context
        // -------------------------------------------------
        Context ctxWithoutWatch = Mockito.mock(Context.class);
        StatusManager smNegative = Mockito.mock(StatusManager.class);

        Mockito.when(ctxWithoutWatch.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);
        Mockito.when(ctxWithoutWatch.getStatusManager()).thenReturn(smNegative);

        URL missingUrl = ConfigurationWatchListUtil.getMainWatchURL(ctxWithoutWatch);
        assertNull("When no watch list is present the method should return null", missingUrl);
        // A WarnStatus with an appropriate message must be added
        Mockito.verify(smNegative).add(Mockito.argThat((Status s) ->
                s instanceof WarnStatus &&
                s.getMessage().contains("Unable to locate ConfigurationWatchList")
        ));
    }
}
