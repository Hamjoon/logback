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
        // Scenario 1: Context does NOT contain a ConfigurationWatchList
        // -------------------------------------------------
        Context ctxWithoutCwl = Mockito.mock(Context.class);
        // The util method looks up the watch list via the constant key
        Mockito.when(ctxWithoutCwl.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(null);

        // Expect null because there is no watch list attached to the context
        assertNull(ConfigurationWatchListUtil.getMainWatchURL(ctxWithoutCwl));

        // -------------------------------------------------
        // Scenario 2: Context contains a ConfigurationWatchList with a main URL
        // -------------------------------------------------
        Context ctxWithCwl = Mockito.mock(Context.class);
        ConfigurationWatchList mockCwl = Mockito.mock(ConfigurationWatchList.class);
        URL expectedUrl = new URL("file:/tmp/logback-test.xml");

        // Stub the watch list to return the expected URL
        Mockito.when(mockCwl.getMainURL()).thenReturn(expectedUrl);
        // Make the context return the mocked watch list
        Mockito.when(ctxWithCwl.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(mockCwl);

        // The util method should now return the URL supplied by the watch list
        assertEquals(expectedUrl, ConfigurationWatchListUtil.getMainWatchURL(ctxWithCwl));
    }
}
