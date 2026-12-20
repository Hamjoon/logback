package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class ConfigurationWatchList_clear_2_STest {

    @Test
    public void testClear() {
        // Arrange: create a watch list and add a couple of files
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        watchList.addFile(new File("test1.xml"));
        watchList.addFile(new File("test2.xml"));

        // Pre‑condition: the list should contain the two files we added
        assertEquals("Watch list should contain two entries before clear()", 2,
                watchList.getCopyOfFileWatchList().size());

        // Act: clear the watch list
        watchList.clear();

        // Assert: the internal list must be empty after clear()
        assertTrue("Watch list should be empty after clear()", 
                watchList.getCopyOfFileWatchList().isEmpty());
    }
}
