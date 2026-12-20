package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;
import java.util.List;

/**
 * Tests the {@link ConfigurationWatchList#clear()} method.
 */
public class ConfigurationWatchList_clear_2_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a watch list and populate it with a main URL and a file entry.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Create a temporary file to use as a watchable resource.
        File tempFile = File.createTempFile("cwl-test", ".tmp");
        tempFile.deleteOnExit(); // ensure cleanup

        URL fileUrl = tempFile.toURI().toURL();

        // Set the main URL and add the file to the watch list.
        watchList.setMainURL(fileUrl);
        watchList.addFile(fileUrl);

        // Verify pre‑conditions.
        assertNotNull("main URL should be set before clear()", watchList.getMainURL());
        List<File> fileWatchList = watchList.getFileWatchList();
        List<Long> lastModifiedList = watchList.getLastModifiedList();
        assertEquals("file watch list should contain one entry before clear()", 1, fileWatchList.size());
        assertEquals("last‑modified list should contain one entry before clear()", 1, lastModifiedList.size());

        // Act: clear the watch list.
        watchList.clear();

        // Assert: all internal collections are emptied and main URL is null.
        assertNull("main URL should be null after clear()", watchList.getMainURL());
        assertTrue("file watch list should be empty after clear()", watchList.getFileWatchList().isEmpty());
        assertTrue("last‑modified list should be empty after clear()", watchList.getLastModifiedList().isEmpty());
    }
}
