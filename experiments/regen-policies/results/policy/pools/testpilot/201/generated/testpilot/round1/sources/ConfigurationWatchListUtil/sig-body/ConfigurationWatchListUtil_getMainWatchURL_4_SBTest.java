package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import java.net.URL;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurationWatchListUtil#getMainWatchURL(Context)}.
 */
public class ConfigurationWatchListUtil_getMainWatchURL_4_SBTest {

    @Test
    public void testGetMainWatchURL() throws Exception {
        // -------------------------------------------------
        // 1) Context contains a ConfigurationWatchList -> URL is returned
        // -------------------------------------------------
        Context ctxWithWatchList = Mockito.mock(Context.class);
        ConfigurationWatchList watchList = Mockito.mock(ConfigurationWatchList.class);
        URL expectedUrl = new URL("file:/tmp/config.xml");

        // stub the watch list to return the expected URL
        Mockito.when(watchList.getMainURL()).thenReturn(expectedUrl);
        // stub the context to return the watch list when queried with the proper key
        Mockito.when(ctxWithWatchList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(watchList);

        URL actualUrl = ConfigurationWatchListUtil.getMainWatchURL(ctxWithWatchList);
        assertSame("The URL returned should be the one supplied by the watch list", expectedUrl, actualUrl);

        // -------------------------------------------------
        // 2) Context does NOT contain a ConfigurationWatchList -> null is returned
        // -------------------------------------------------
        Context ctxWithoutWatchList = Mockito.mock(Context.class);
        // context returns null for the watch‑list key
        Mockito.when(ctxWithoutWatchList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(null);

        URL nullResult = ConfigurationWatchListUtil.getMainWatchURL(ctxWithoutWatchList);
        assertNull("When no ConfigurationWatchList is present the method should return null", nullResult);
    }
}
