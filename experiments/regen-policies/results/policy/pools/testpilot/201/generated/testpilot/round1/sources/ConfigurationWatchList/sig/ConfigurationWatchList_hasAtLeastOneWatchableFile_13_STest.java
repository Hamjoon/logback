package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link ConfigurationWatchList#hasAtLeastOneWatchableFile()}.
 */
public class ConfigurationWatchList_hasAtLeastOneWatchableFile_13_STest {

    @Test
    public void testHasAtLeastOneWatchableFile() throws Exception {
        // Create the object under test
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // 1. No files added – should be false
        assertFalse("Empty watch list must report no watchable files", watchList.hasAtLeastOneWatchableFile());

        // 2. Add a non‑existent file – still false
        File nonExistent = new File("nonexistent-" + System.nanoTime() + ".xml");
        // Ensure the file really does not exist
        if (nonExistent.exists()) {
            fail("Test precondition failed: temporary file unexpectedly exists");
        }
        watchList.addFile(nonExistent.getAbsolutePath());
        assertFalse("Watch list with only non‑existent file must report no watchable files",
                watchList.hasAtLeastOneWatchableFile());

        // 3. Add a real temporary file – should become true
        Path tempPath = Files.createTempFile("logback-test-", ".xml");
        File existent = tempPath.toFile();
        // The file exists on disk now
        assertTrue("Temporary file should exist", existent.isFile());

        // Add the existing file to the watch list
        watchList.addFile(existent.getAbsolutePath());

        // Now the method must return true because at least one file is watchable
        assertTrue("Watch list with an existing file must report at least one watchable file",
                watchList.hasAtLeastOneWatchableFile());

        // Clean up the temporary file
        Files.deleteIfExists(tempPath);
    }
}
