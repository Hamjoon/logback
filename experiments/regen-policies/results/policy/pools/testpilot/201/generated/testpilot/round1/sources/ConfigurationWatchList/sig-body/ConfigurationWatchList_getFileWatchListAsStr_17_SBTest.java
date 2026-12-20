package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

public class ConfigurationWatchList_getFileWatchListAsStr_17_SBTest {

    @Test
    public void testGetFileWatchListAsStr() throws IOException {
        // Create a fresh watch list
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // 1. Empty list should yield an empty string
        assertEquals("", watchList.getFileWatchListAsStr());

        // 2. Add two temporary files and verify the formatted output
        File f1 = File.createTempFile("test1", ".tmp");
        File f2 = File.createTempFile("test2", ".tmp");
        f1.deleteOnExit();
        f2.deleteOnExit();

        // The ConfigurationWatchList API accepts a file path as a String
        watchList.addFile(f1.getAbsolutePath());
        watchList.addFile(f2.getAbsolutePath());

        // Expected format: "<path1>, <path2>"
        String expected = f1.getPath() + ", " + f2.getPath();
        assertEquals(expected, watchList.getFileWatchListAsStr());
    }
}
