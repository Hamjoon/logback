package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.net.URL;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#setMainURL(java.net.URL)}.
 */
public class ConfigurationWatchList_setMainURL_3_STest {

    @Test
    public void testSetMainURL() throws Exception {
        // Create a temporary file to act as a dummy configuration file
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL configUrl = tempFile.toURI().toURL();

        // Instantiate the class under test
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Pre‑condition: main URL should be null and watch list empty
        assertNull("Main URL should be null before setting", watchList.getMainURL());
        List<URL> before = watchList.getWatchList();
        assertTrue("Watch list should be empty before setting", before.isEmpty());

        // Exercise the method under test
        watchList.setMainURL(configUrl);

        // Verify that the main URL is stored correctly
        assertEquals("Main URL should be the one that was set", configUrl, watchList.getMainURL());

        // Verify that the URL has been added to the watch list
        List<URL> after = watchList.getWatchList();
        assertThat("Watch list should contain the main URL after setting", after,
                Matchers.hasItem(configUrl));

        // Verify that the watch list size is exactly one (no duplicates added)
        assertEquals("Watch list should contain exactly one entry", 1, after.size());
    }
}
