package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.MalformedURLException;
import java.net.URL;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_getMainWatchURL_3_STest {

    @Test
    public void testGetMainWatchURL() throws MalformedURLException {
        // --------------------------------------------------------------------
        // 1) Normal case – a ConfigurationWatchList is present and returns a URL
        // --------------------------------------------------------------------
        Context ctxWithWatchList = Mockito.mock(Context.class);
        ConfigurationWatchList watchList = Mockito.mock(ConfigurationWatchList.class);
        URL expectedUrl = new URL("file:/tmp/logback-test.xml");

        Mockito.when(watchList.getMainURL()).thenReturn(expectedUrl);
        Mockito.when(ctxWithWatchList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(watchList);

        URL actualUrl = ConfigurationWatchListUtil.getMainWatchURL(ctxWithWatchList);
        assertEquals("The returned URL should be the one supplied by the watch list", expectedUrl, actualUrl);

        // --------------------------------------------------------------------
        // 2) No watch list attached to the context – should return null
        // --------------------------------------------------------------------
        Context ctxWithoutWatchList = Mockito.mock(Context.class);
        Mockito.when(ctxWithoutWatchList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(null);

        assertNull("When no ConfigurationWatchList is present the method must return null",
                ConfigurationWatchListUtil.getMainWatchURL(ctxWithoutWatchList));

        // --------------------------------------------------------------------
        // 3) Null context – the method throws NullPointerException (as per current implementation)
        // --------------------------------------------------------------------
        assertThrows("When the supplied Context is null the method must throw NPE",
                NullPointerException.class,
                () -> ConfigurationWatchListUtil.getMainWatchURL(null));
    }
}
