package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#getUrlWatchListAsStr()}.
 */
public class ConfigurationWatchList_getUrlWatchListAsStr_16_STest {

    @Test
    public void testGetUrlWatchListAsStr() throws Exception {
        // 1. When the watch list is empty the method should return an empty string.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        assertEquals("Empty watch list should yield empty string",
                "", watchList.getUrlWatchListAsStr());

        // 2. Populate the watch list with two temporary files.
        File f1 = File.createTempFile("logback-test1", ".xml");
        File f2 = File.createTempFile("logback-test2", ".xml");
        f1.deleteOnExit();
        f2.deleteOnExit();

        URL url1 = f1.toURI().toURL();
        URL url2 = f2.toURI().toURL();

        watchList.addToWatchList(url1);
        watchList.addToWatchList(url2);

        // 3. Retrieve the string representation.
        String result = watchList.getUrlWatchListAsStr();

        // 4. Verify that the result contains both URLs and the comma separator.
        assertThat("Result should contain both URLs and a comma separator",
                result, Matchers.allOf(
                        Matchers.containsString(url1.toString()),
                        Matchers.containsString(url2.toString()),
                        Matchers.containsString(",") // use literal comma instead of missing constant
                ));

        // 5. Verify the exact ordering (url1,comma,url2) – this is the contract of the method.
        String expected = url1.toString() + "," + url2.toString(); // literal comma
        assertEquals("String representation should match the expected ordering", expected, result);
    }
}
