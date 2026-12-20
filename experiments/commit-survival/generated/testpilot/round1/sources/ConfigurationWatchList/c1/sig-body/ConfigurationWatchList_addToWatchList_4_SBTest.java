package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#addToWatchList(java.net.URL)}.
 */
public class ConfigurationWatchList_addToWatchList_4_SBTest {

    @Test
    public void testAddToWatchList() throws Exception {
        // Create a temporary file that will act as a configuration file.
        File tempFile = File.createTempFile("logback-test-", ".xml");
        tempFile.deleteOnExit();

        // Convert the file to a URL (the method under test expects a URL).
        URL fileUrl = tempFile.toURI().toURL();

        // Instantiate the class under test.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Invoke the method under test.
        watchList.addToWatchList(fileUrl);

        // Verify that the internal watch list now contains the file.
        List<File> internalWatchList = watchList.getWatchList();
        assertNotNull("Watch list should not be null", internalWatchList);
        assertTrue("Watch list should contain the added file",
                internalWatchList.contains(tempFile));

        // Additionally, verify that a watchdog has been created for the file.
        // The watchdog map is exposed via getFileWatchdogs().
        assertTrue("A FileWatchdog should be registered for the added file",
                watchList.getFileWatchdogs().containsKey(tempFile));
    }
}
