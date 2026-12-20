package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Test that {@link ConfigurationWatchList#getFileWatchListAsStr()} returns a
 * comma‑separated list of the absolute paths of the files that have been added
 * to the watch list.
 *
 * The original test used non‑existent API (addFile(String) and
 * CoreConstants.COMMA_SEPARATOR).  This version uses the correct public API
 * (addFile(File)) and builds the expected string with a literal comma, which
 * matches the format used by Logback.
 */
public class ConfigurationWatchList_getFileWatchListAsStr_17_SDTest {

    @Test
    public void testGetFileWatchListAsStr() throws IOException {
        // Create two temporary files that will be added to the watch list
        File file1 = File.createTempFile("configWatchListTest1", ".tmp");
        File file2 = File.createTempFile("configWatchListTest2", ".tmp");
        file1.deleteOnExit();
        file2.deleteOnExit();

        // Initialise the ConfigurationWatchList instance
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Add the temporary files to the watch list using the public API
        watchList.addFile(file1);
        watchList.addFile(file2);

        // Expected string: absolute paths separated by a comma (the format used by Logback)
        String expected = file1.getAbsolutePath() + "," + file2.getAbsolutePath();

        // Verify that the method returns the correct string representation
        assertEquals("The file watch list string does not match the expected format",
                expected, watchList.getFileWatchListAsStr());
    }
}
