package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link ConfigurationWatchList#hasAtLeastOneWatchableFile()}.
 */
public class ConfigurationWatchList_hasAtLeastOneWatchableFile_13_SBDTest {

    @Test
    public void testHasAtLeastOneWatchableFile() throws IOException {
        // Create a fresh ConfigurationWatchList instance.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Initially there are no watchable files.
        assertFalse("Watch list should be empty initially", watchList.hasAtLeastOneWatchableFile());

        // Create a temporary file to act as a watchable configuration file.
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();

        // Add the temporary file to the watch list.
        watchList.addFile(tempFile);

        // Now the watch list should report that it has at least one watchable file.
        assertTrue("Watch list should contain a watchable file after adding one", watchList.hasAtLeastOneWatchableFile());
    }
}
