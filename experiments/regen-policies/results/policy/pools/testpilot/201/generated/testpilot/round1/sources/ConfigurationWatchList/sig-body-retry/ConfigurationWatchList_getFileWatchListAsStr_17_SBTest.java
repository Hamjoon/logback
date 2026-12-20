package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Fixed test for {@link ConfigurationWatchList#getFileWatchListAsStr()}.
 *
 * The original test used a non‑existent {@code addFile(String)} method.
 * The current Logback API provides {@code addFile(File)} instead, so the
 * test now adds {@link File} instances directly.
 */
public class ConfigurationWatchList_getFileWatchListAsStr_17_SBTest {

    @Test
    public void testGetFileWatchListAsStr() throws IOException {
        // 1. Create a fresh watch list – it should be empty.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        assertEquals("", watchList.getFileWatchListAsStr());

        // 2. Create two temporary files.
        File f1 = File.createTempFile("test1", ".tmp");
        File f2 = File.createTempFile("test2", ".tmp");
        f1.deleteOnExit();
        f2.deleteOnExit();

        // 3. Add the files to the watch list using the correct API.
        watchList.addFile(f1);
        watchList.addFile(f2);

        // 4. Verify the string representation.
        // The expected format is: "<path1>, <path2>"
        String expected = f1.getPath() + ", " + f2.getPath();
        assertEquals(expected, watchList.getFileWatchListAsStr());
    }
}
