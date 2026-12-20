package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.MalformedURLException;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#addToWatchList(java.net.URL)}.
 * The method simply delegates to {@code addAsFileToWatch(URL)}.
 * We verify that the URL is correctly added to the internal watch list.
 */
public class ConfigurationWatchList_addToWatchList_4_SBTest {

    @Test
    public void testAddToWatchList() throws MalformedURLException {
        // Arrange: create a URL and a fresh watch‑list instance.
        URL testUrl = new URL("file:/tmp/test-config.xml");
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Act: invoke the method under test.
        watchList.addToWatchList(testUrl);

        // Assert: the URL should now be present in the watch‑list.
        List<URL> recordedUrls = watchList.getCopyOfURLList();
        assertNotNull("The internal URL list must not be null", recordedUrls);
        assertTrue("The URL passed to addToWatchList must be stored in the watch list",
                recordedUrls.contains(testUrl));
    }
}
