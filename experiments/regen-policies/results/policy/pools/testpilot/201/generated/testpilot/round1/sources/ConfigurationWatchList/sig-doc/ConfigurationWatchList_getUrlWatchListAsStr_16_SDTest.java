package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.*;

public class ConfigurationWatchList_getUrlWatchListAsStr_16_SDTest {

    @Test
    public void testGetUrlWatchListAsStr() throws Exception {
        // Create a fresh instance – no URLs have been added yet.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Empty list should yield an empty string.
        assertEquals("When no URLs are registered the result must be empty",
                "", watchList.getUrlWatchListAsStr());

        // Add two distinct URLs.
        URL url1 = new URL("file:/tmp/config1.xml");
        URL url2 = new URL("file:/tmp/config2.xml");
        watchList.addToWatchList(url1);
        watchList.addToWatchList(url2);

        // Expected string is the two URLs separated by CoreConstants.COMMA_SEPARATOR.
        String expected = url1.toString() + CoreConstants.COMMA_SEPARATOR + url2.toString();

        assertEquals("The concatenated URL string does not match the expected format",
                expected, watchList.getUrlWatchListAsStr());
    }
}
