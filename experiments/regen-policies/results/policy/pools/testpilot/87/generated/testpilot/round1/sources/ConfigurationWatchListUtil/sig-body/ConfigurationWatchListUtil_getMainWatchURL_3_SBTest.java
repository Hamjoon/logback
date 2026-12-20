package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_getMainWatchURL_3_SBTest {

    @Test
    public void testGetMainWatchURL() throws Exception {
        // -------------------------------------------------
        // Scenario 1: a ConfigurationWatchList is present in the Context
        // -------------------------------------------------
        Context contextWithCwl = Mockito.mock(Context.class);
        ConfigurationWatchList cwl = Mockito.mock(ConfigurationWatchList.class);
        URL expectedUrl = new URL("file:/tmp/config.xml");

        // stub the watch list to return the expected URL
        Mockito.when(cwl.getMainURL()).thenReturn(expectedUrl);
        // stub the context to return the watch list for the well‑known key
        Mockito.when(contextWithCwl.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(cwl);

        URL actualUrl = ConfigurationWatchListUtil.getMainWatchURL(contextWithCwl);
        assertEquals("The returned URL should be the one supplied by the ConfigurationWatchList",
                expectedUrl, actualUrl);

        // -------------------------------------------------
        // Scenario 2: no ConfigurationWatchList in the Context (null)
        // -------------------------------------------------
        Context contextWithoutCwl = Mockito.mock(Context.class);
        // the key lookup returns null, simulating a missing watch list
        Mockito.when(contextWithoutCwl.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);

        URL nullResult = ConfigurationWatchListUtil.getMainWatchURL(contextWithoutCwl);
        assertNull("When no ConfigurationWatchList is present the method should return null", nullResult);
    }
}
