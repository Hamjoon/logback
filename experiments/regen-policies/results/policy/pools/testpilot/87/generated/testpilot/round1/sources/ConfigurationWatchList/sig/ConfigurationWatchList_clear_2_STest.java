package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link ConfigurationWatchList#clear()}.
 */
public class ConfigurationWatchList_clear_2_STest {

    @Test
    public void testClear() {
        // Arrange: create a watch list and add a couple of files
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        watchList.addFile(new File("src/test/resources/logback-test1.xml"));
        watchList.addFile(new File("src/test/resources/logback-test2.xml"));

        // Pre‑condition: the list should contain the two files we added
        assertEquals("Pre‑condition failed: expected 2 files before clear()", 2, watchList.getFileWatchList().size());

        // Act: clear the watch list
        watchList.clear();

        // Assert: the internal list must be empty after clear()
        assertTrue("Watch list should be empty after clear()", watchList.getFileWatchList().isEmpty());
        // Also verify that the size is zero (redundant but explicit)
        assertEquals("Size should be zero after clear()", 0, watchList.getFileWatchList().size());
    }
}
