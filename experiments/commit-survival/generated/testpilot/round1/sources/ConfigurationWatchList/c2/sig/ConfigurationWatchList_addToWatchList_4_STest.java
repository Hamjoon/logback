package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#addToWatchList(java.net.URL)}.
 */
public class ConfigurationWatchList_addToWatchList_4_STest {

    @Test
    public void testAddToWatchList() throws Exception {
        // Arrange: create a fresh watch list and a test URL
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        URL testUrl = new URL("file:/tmp/logback-test.xml");

        // Act: add the URL to the watch list
        watchList.addToWatchList(testUrl);

        // Assert: the internal list should now contain the URL exactly once
        List<URL> copy = watchList.getCopyOfWatchList();
        assertNotNull("The copy of the watch list must not be null", copy);
        assertEquals("The watch list should contain exactly one entry", 1, copy.size());
        assertTrue("The watch list should contain the URL that was added", copy.contains(testUrl));

        // Adding the same URL again should not create a duplicate entry
        watchList.addToWatchList(testUrl);
        List<URL> copyAfterDuplicate = watchList.getCopyOfWatchList();
        assertEquals("Adding the same URL again must not increase the list size", 1, copyAfterDuplicate.size());
    }
}
