package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link ConfigurationWatchList#getFileWatchListAsStr()}.
 */
public class ConfigurationWatchList_getFileWatchListAsStr_17_STest {

    @Test
    public void testGetFileWatchListAsStr() throws IOException {
        // Create a fresh watch list
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // 1. When no files have been added the method should return an empty string
        assertEquals("Empty watch list should yield empty string",
                "", watchList.getFileWatchListAsStr());

        // 2. Add two temporary files and verify the string representation
        File f1 = File.createTempFile("watchlist-test1", ".tmp");
        File f2 = File.createTempFile("watchlist-test2", ".tmp");
        // Ensure the temp files are removed after the JVM exits
        f1.deleteOnExit();
        f2.deleteOnExit();

        // Add the files to the watch list (using absolute paths)
        watchList.addFile(f1.getAbsolutePath());
        watchList.addFile(f2.getAbsolutePath());

        // Build the expected string – files are concatenated in insertion order,
        // separated by the CoreConstants.COMMA_SEPARATOR
        String expected = f1.getAbsolutePath()
                + CoreConstants.COMMA_SEPARATOR
                + f2.getAbsolutePath();

        String actual = watchList.getFileWatchListAsStr();

        assertEquals("Watch list string should contain the two file paths separated by a comma",
                expected, actual);
    }
}
