package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.assertEquals;

public class ConfigurationWatchList_getUrlWatchListAsStr_16_SBDTest {

    @Test
    public void testGetUrlWatchListAsStr() throws Exception {
        // Arrange: create a ConfigurationWatchList and populate it with known URLs
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        URL url1 = new URL("file:/tmp/config1.xml");
        URL url2 = new URL("file:/tmp/config2.xml");

        // The public API to add URLs to the watch list is addToWatchList
        watchList.addToWatchList(url1);
        watchList.addToWatchList(url2);

        // Act: retrieve the string representation
        String result = watchList.getUrlWatchListAsStr();

        // Assert: the result should be the URLs joined by ", "
        String expected = "file:/tmp/config1.xml, file:/tmp/config2.xml";
        assertEquals(expected, result);
    }
}
