package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList.WatchEntry;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.net.URL;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#emptyWatchLists()}.
 */
public class ConfigurationWatchList_emptyWatchLists_8_STest {

    @Test
    public void testEmptyWatchLists() throws Exception {
        // Create a watch list and add two distinct entries (a file and a URL)
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // add a dummy file entry
        File dummyFile = File.createTempFile("logback-test", ".xml");
        dummyFile.deleteOnExit();
        watchList.addFile(dummyFile.getAbsolutePath());

        // add a dummy URL entry
        URL dummyUrl = new URL("file:" + dummyFile.getAbsolutePath());
        watchList.addURL(dummyUrl);

        // Verify that the internal watch list now contains two entries
        List<WatchEntry> beforeEmpty = watchList.getCopyOfWatchList();
        assertThat("Watch list should contain two entries before emptying", beforeEmpty, hasSize(2));

        // Call the method under test
        watchList.emptyWatchLists();

        // Verify that the watch list is now empty
        List<WatchEntry> afterEmpty = watchList.getCopyOfWatchList();
        assertThat("Watch list should be empty after calling emptyWatchLists()", afterEmpty, hasSize(0));

        // Calling emptyWatchLists() again must not throw and must keep the list empty
        watchList.emptyWatchLists();
        List<WatchEntry> afterSecondEmpty = watchList.getCopyOfWatchList();
        assertThat("Watch list should remain empty after a second call to emptyWatchLists()", afterSecondEmpty, hasSize(0));
    }
}
