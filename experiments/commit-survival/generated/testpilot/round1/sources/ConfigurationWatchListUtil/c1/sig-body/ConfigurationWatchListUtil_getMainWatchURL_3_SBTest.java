package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import java.net.URL;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurationWatchListUtil#getMainWatchURL(Context)}.
 * The single test method verifies both the null‑watch‑list case and the
 * normal case where a {@link ConfigurationWatchList} is present in the
 * {@link Context}.
 */
public class ConfigurationWatchListUtil_getMainWatchURL_3_SBTest {

    @Test
    public void testGetMainWatchURL() throws Exception {
        // ------------------------------------------------------------
        // Scenario 1: Context does NOT contain a ConfigurationWatchList
        // ------------------------------------------------------------
        Context ctxWithoutCwl = Mockito.mock(Context.class);
        // The util looks up the watch list via the CoreConstants key.
        Mockito.when(ctxWithoutCwl.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(null);

        // Expect a null result when no watch list is present.
        assertNull("Expected null when no ConfigurationWatchList is attached to the context",
                   ConfigurationWatchListUtil.getMainWatchURL(ctxWithoutCwl));

        // ------------------------------------------------------------
        // Scenario 2: Context contains a ConfigurationWatchList with a main URL
        // ------------------------------------------------------------
        Context ctxWithCwl = Mockito.mock(Context.class);
        ConfigurationWatchList mockCwl = Mockito.mock(ConfigurationWatchList.class);
        URL expectedUrl = new URL("file:/tmp/logback-test.xml");

        // Stub the watch list to return the expected URL.
        Mockito.when(mockCwl.getMainURL()).thenReturn(expectedUrl);
        // Make the context return the mocked watch list.
        Mockito.when(ctxWithCwl.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(mockCwl);

        // The util should forward the URL from the watch list.
        URL actualUrl = ConfigurationWatchListUtil.getMainWatchURL(ctxWithCwl);
        assertEquals("The returned URL should match the one provided by ConfigurationWatchList",
                     expectedUrl, actualUrl);
    }
}
