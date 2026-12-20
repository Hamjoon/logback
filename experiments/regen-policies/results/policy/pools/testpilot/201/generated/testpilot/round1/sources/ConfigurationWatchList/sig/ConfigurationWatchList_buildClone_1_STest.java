package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@link ConfigurationWatchList#buildClone()} method.
 */
public class ConfigurationWatchList_buildClone_1_STest {

    @Test
    public void testBuildClone() throws Exception {
        // -----------------------------------------------------------------
        // Prepare an original ConfigurationWatchList with a non‑trivial state
        // -----------------------------------------------------------------
        ConfigurationWatchList original = new ConfigurationWatchList();

        // set a refresh period
        long refreshPeriod = 12345L;
        original.setRefreshPeriod(refreshPeriod);

        // create a temporary file to act as a configuration file
        File tempFile = File.createTempFile("cwl-test", ".xml");
        tempFile.deleteOnExit();

        // set the main watch list (a list containing the temporary file)
        List<File> watchList = new ArrayList<>();
        watchList.add(tempFile);
        original.setMainWatchList(watchList);

        // set the main watch URL (the URL of the temporary file)
        URL mainUrl = tempFile.toURI().toURL();
        original.setMainWatchURL(mainUrl);

        // -----------------------------------------------------------------
        // Build the clone
        // -----------------------------------------------------------------
        ConfigurationWatchList clone = original.buildClone();

        // -----------------------------------------------------------------
        // Verify that the clone is a distinct object with identical state
        // -----------------------------------------------------------------
        assertNotSame("Clone should be a different instance", original, clone);
        assertEquals("Refresh period must be copied", refreshPeriod, clone.getRefreshPeriod());
        assertEquals("Main watch URL must be copied", mainUrl, clone.getMainWatchURL());

        // The watch list should contain the same files (equal content) but be a different list instance
        List<File> originalWatchListCopy = original.getCopyOfWatchList();
        List<File> cloneWatchListCopy = clone.getCopyOfWatchList();

        assertEquals("Watch list size must be equal", originalWatchListCopy.size(), cloneWatchListCopy.size());
        assertEquals("Watch list content must be equal", originalWatchListCopy, cloneWatchListCopy);
        assertNotSame("Watch list objects must be different", originalWatchListCopy, cloneWatchListCopy);

        // -----------------------------------------------------------------
        // Mutate the original and ensure the clone remains unchanged
        // -----------------------------------------------------------------
        // Change primitive field
        original.setRefreshPeriod(999L);
        assertNotEquals("Clone's refresh period must stay unchanged after original mutation",
                original.getRefreshPeriod(), clone.getRefreshPeriod());

        // Change URL field
        original.setMainWatchURL(null);
        assertNotNull("Clone's main watch URL must stay unchanged after original mutation", clone.getMainWatchURL());

        // Add another file to the original watch list and verify the clone's list is unaffected
        File anotherTemp = File.createTempFile("cwl-test-2", ".xml");
        anotherTemp.deleteOnExit();
        original.getCopyOfWatchList().add(anotherTemp); // mutate original's internal list

        assertEquals("Clone's watch list size must stay unchanged after original mutation",
                cloneWatchListCopy.size(), clone.getCopyOfWatchList().size());
        assertFalse("Clone's watch list must not contain the newly added file",
                clone.getCopyOfWatchList().contains(anotherTemp));
    }
}
