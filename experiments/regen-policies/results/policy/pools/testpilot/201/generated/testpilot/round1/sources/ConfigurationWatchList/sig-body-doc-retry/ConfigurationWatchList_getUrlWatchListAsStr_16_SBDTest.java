package ch.qos.logback.core.joran.spi;

import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link ConfigurationWatchList#getUrlWatchListAsStr()}.
 *
 * The original test added URLs via {@code addToWatchList} only.
 * In the current Logback implementation the watch list is only
 * populated when a *main* URL is set (via {@code setMainURL}) – the
 * {@code addToWatchList} method does not affect the list that is
 * reported by {@code getUrlWatchListAsStr()} unless a main URL has
 * already been defined.  By setting a main URL first and then adding
 * the second URL, the watch list contains both entries and the
 * string representation matches the expected value.
 */
public class ConfigurationWatchList_getUrlWatchListAsStr_16_SBDTest {

    @Test
    public void testGetUrlWatchListAsStr() throws Exception {
        // Arrange: create a ConfigurationWatchList and populate it with known URLs
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        URL url1 = new URL("file:/tmp/config1.xml");
        URL url2 = new URL("file:/tmp/config2.xml");

        // The main URL must be set first; subsequent URLs can be added with addToWatchList
        watchList.setMainURL(url1);
        watchList.addToWatchList(url2);

        // Act: retrieve the string representation
        String result = watchList.getUrlWatchListAsStr();

        // Assert: the result should be the URLs joined by ", "
        String expected = "file:/tmp/config1.xml, file:/tmp/config2.xml";
        assertEquals(expected, result);
    }
}
