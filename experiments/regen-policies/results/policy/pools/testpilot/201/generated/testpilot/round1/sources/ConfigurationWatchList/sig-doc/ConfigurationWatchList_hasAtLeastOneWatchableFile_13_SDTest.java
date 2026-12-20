package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link ConfigurationWatchList#hasAtLeastOneWatchableFile()}.
 */
public class ConfigurationWatchList_hasAtLeastOneWatchableFile_13_SDTest {

    @Test
    public void testHasAtLeastOneWatchableFile() throws IOException {
        // Create a fresh watch list – it should report no watchable files.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        assertFalse("Initially there should be no watchable files",
                watchList.hasAtLeastOneWatchableFile());

        // Create a temporary file and register it with the watch list.
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit(); // ensure cleanup after the test run
        watchList.addFile(tempFile.getAbsolutePath());

        // After adding a file the watch list must report at least one watchable file.
        assertTrue("After adding a file the watch list should report a watchable file",
                watchList.hasAtLeastOneWatchableFile());
    }
}
