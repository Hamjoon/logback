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
 * Test for {@link ConfigurationWatchList#addToWatchList(URL)}.
 */
public class ConfigurationWatchList_addToWatchList_4_STest {

    @Test
    public void testAddToWatchList() throws Exception {
        // Arrange: create a fresh watch list and a temporary file URL
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL testUrl = tempFile.toURI().toURL();

        // Act: add the URL to the watch list
        watchList.addToWatchList(testUrl);

        // Assert: the internal list should contain exactly the added URL
        List<URL> copy = watchList.getCopyOfWatchList();
        assertEquals("Watch list should contain exactly one entry", 1, copy.size());
        assertThat("Watch list should contain the added URL", copy, Matchers.hasItem(testUrl));
    }
}
