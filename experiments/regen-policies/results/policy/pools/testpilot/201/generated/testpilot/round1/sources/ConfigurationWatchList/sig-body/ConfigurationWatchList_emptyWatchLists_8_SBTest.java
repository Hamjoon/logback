package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#emptyWatchLists()}.
 */
public class ConfigurationWatchList_emptyWatchLists_8_SBTest {

    @Test
    public void testEmptyWatchLists() throws Exception {
        // 1. Fresh instance – both internal lists are null → should be empty.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        assertTrue("Both watch lists are null, should be reported as empty", watchList.emptyWatchLists());

        // 2. Add a file watch entry – fileWatchList becomes non‑empty → should be reported as not empty.
        watchList.addFile("dummy.xml");
        assertFalse("After adding a file, watch list should not be empty", watchList.emptyWatchLists());

        // 3. New instance, add a URL watch entry – urlWatchList becomes non‑empty → should be reported as not empty.
        watchList = new ConfigurationWatchList();
        URL url = new URL("file:/dummy.xml");
        watchList.addURL(url);
        assertFalse("After adding a URL, watch list should not be empty", watchList.emptyWatchLists());

        // 4. Clear the URL watch list by creating a fresh instance again – should be empty again.
        watchList = new ConfigurationWatchList();
        assertTrue("A fresh instance after previous modifications should be empty again", watchList.emptyWatchLists());
    }
}
