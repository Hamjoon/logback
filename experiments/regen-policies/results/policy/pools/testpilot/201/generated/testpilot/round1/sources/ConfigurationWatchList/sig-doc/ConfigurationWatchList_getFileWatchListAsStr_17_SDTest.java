package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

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

        // Add the temporary files to the watch list
        watchList.addFile(file1.getAbsolutePath());
        watchList.addFile(file2.getAbsolutePath());

        // Expected string: absolute paths separated by the comma separator defined in CoreConstants
        String expected = file1.getAbsolutePath() + CoreConstants.COMMA_SEPARATOR + file2.getAbsolutePath();

        // Verify that the method returns the correct string representation
        assertEquals("The file watch list string does not match the expected format",
                expected, watchList.getFileWatchListAsStr());
    }
}
