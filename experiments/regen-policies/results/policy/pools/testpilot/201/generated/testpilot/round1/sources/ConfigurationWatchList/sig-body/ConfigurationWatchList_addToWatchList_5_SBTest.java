package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;

import static org.mockito.Mockito.*;

public class ConfigurationWatchList_addToWatchList_5_SBTest {

    @Test
    public void testAddToWatchList() throws Exception {
        // Create a spy of ConfigurationWatchList so we can verify internal calls
        ConfigurationWatchList watchList = Mockito.spy(new ConfigurationWatchList());

        // Stub the internal helper methods to do nothing (avoid side‑effects)
        doNothing().when(watchList).addAsFileToWatch(any(URL.class));
        doNothing().when(watchList).addAsHTTP_or_HTTPS_URLToWatch(any(URL.class));

        // ----------- 1. file protocol -----------
        URL fileUrl = new URL("file:/tmp/test.xml");
        watchList.addToWatchList(fileUrl);

        // Verify that the file‑specific method was invoked and the HTTP one was not
        verify(watchList, times(1)).addAsFileToWatch(eq(fileUrl));
        verify(watchList, never()).addAsHTTP_or_HTTPS_URLToWatch(any(URL.class));

        // Reset interactions before the next scenario
        clearInvocations(watchList);

        // ----------- 2. http protocol -----------
        URL httpUrl = new URL("http://example.com/config.xml");
        watchList.addToWatchList(httpUrl);

        // Verify that the HTTP‑specific method was invoked and the file one was not
        verify(watchList, times(1)).addAsHTTP_or_HTTPS_URLToWatch(eq(httpUrl));
        verify(watchList, never()).addAsFileToWatch(any(URL.class));
    }
}
