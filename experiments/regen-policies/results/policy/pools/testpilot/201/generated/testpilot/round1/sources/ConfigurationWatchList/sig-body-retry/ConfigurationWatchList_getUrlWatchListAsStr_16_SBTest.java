package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#getUrlWatchListAsStr()}.
 */
public class ConfigurationWatchList_getUrlWatchListAsStr_16_SBTest {

    @Test
    public void testGetUrlWatchListAsStr() throws Exception {
        // Create a fresh ConfigurationWatchList instance.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // 1. When no URLs have been added the method should return an empty string.
        assertEquals("Expected empty string for an empty watch list",
                     "", watchList.getUrlWatchListAsStr());

        // 2. Add a couple of URLs and verify the string representation.
        //    Use a real temporary file for the file URL so that the watch list accepts it.
        File tempFile = File.createTempFile("config1", ".xml");
        tempFile.deleteOnExit(); // clean up after the test
        URL url1 = tempFile.toURI().toURL();               // e.g. file:/tmp/.../config1.xml
        URL url2 = new URL("http://example.com/config2.xml");

        watchList.addToWatchList(url1);
        watchList.addToWatchList(url2);

        // The method joins the URLs with ", " preserving insertion order.
        String expected = url1.toString() + ", " + url2.toString();
        assertEquals("The concatenated URL string does not match the expected format",
                     expected, watchList.getUrlWatchListAsStr());

        // 3. Adding a duplicate URL should appear twice (the method does not deduplicate).
        watchList.addToWatchList(url1);
        String expectedWithDuplicate = expected + ", " + url1.toString();
        assertEquals("Duplicate URLs should be reflected in the output string",
                     expectedWithDuplicate, watchList.getUrlWatchListAsStr());
    }
}
