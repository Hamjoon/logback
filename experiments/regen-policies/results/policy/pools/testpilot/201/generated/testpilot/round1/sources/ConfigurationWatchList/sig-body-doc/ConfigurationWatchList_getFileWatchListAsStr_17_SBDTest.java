package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationWatchList_getFileWatchListAsStr_17_SBDTest {

    @Test
    public void testGetFileWatchListAsStr() {
        // 1. Verify behavior with an empty watch list
        ConfigurationWatchList emptyList = new ConfigurationWatchList();
        String emptyResult = emptyList.getFileWatchListAsStr();
        assertEquals("Empty watch list should yield an empty string", "", emptyResult);

        // 2. Populate the watch list with two distinct files
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        watchList.addFile("src/main/resources/logback.xml");
        watchList.addFile("src/main/resources/extra.xml");

        // 3. Retrieve the string representation
        String result = watchList.getFileWatchListAsStr();

        // 4. Expected string – paths joined by a comma and a space
        String expected = "src/main/resources/logback.xml, src/main/resources/extra.xml";

        // 5. Assert that the actual string matches the expected format
        assertEquals("The file watch list string representation is incorrect", expected, result);
    }
}
