package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#clear()}.
 */
public class ConfigurationWatchList_clear_2_STest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a watch list and populate it with a file and a main URL.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();

        // add a file to be watched
        watchList.addFile(tempFile);
        // set a main URL (simulating a configuration file location)
        URL mainUrl = tempFile.toURI().toURL();
        watchList.setMainURL(mainUrl);

        // Pre‑condition checks: the watch list should contain the file and the main URL flag should be set.
        assertFalse("File watch list should not be empty before clear()", watchList.getFileWatchList().isEmpty());
        assertTrue("Main URL flag should be set before clear()", watchList.isMainURLSet());

        // Act: clear the watch list.
        watchList.clear();

        // Assert: after clear the internal collections and flags must be reset.
        assertTrue("File watch list should be empty after clear()", watchList.getFileWatchList().isEmpty());
        assertFalse("Main URL flag should be cleared", watchList.isMainURLSet());
        // The other main‑resource flags should also be cleared.
        assertFalse("Main watch file flag should be cleared", watchList.isMainWatchFileSet());
        assertFalse("Main watch URL flag should be cleared", watchList.isMainWatchURLSet());
    }
}
