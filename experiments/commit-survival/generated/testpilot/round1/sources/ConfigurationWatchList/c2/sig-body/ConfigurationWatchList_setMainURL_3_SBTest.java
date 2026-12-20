package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurationWatchList#setMainURL(java.net.URL)}.
 */
public class ConfigurationWatchList_setMainURL_3_SBTest {

    @Test
    public void testSetMainURL() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify behaviour when a null URL is supplied
        // -----------------------------------------------------------------
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // invoke with null
        watchList.setMainURL(null);

        // reflectively obtain the private 'mainURL' field
        Field mainURLField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLField.setAccessible(true);
        Object mainURLValue = mainURLField.get(watchList);
        assertNull("mainURL should be null after setting null", mainURLValue);

        // reflectively obtain the private 'fileWatchList' field
        Field fileWatchListField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        fileWatchListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> fileWatchList = (List<File>) fileWatchListField.get(watchList);
        assertTrue("fileWatchList should be empty after setting null mainURL", fileWatchList.isEmpty());

        // -----------------------------------------------------------------
        // 2. Verify behaviour when a non‑null URL is supplied
        // -----------------------------------------------------------------
        // create a temporary file that definitely exists
        File tempFile = File.createTempFile("cwl-test-", ".tmp");
        tempFile.deleteOnExit();
        URL tempURL = tempFile.toURI().toURL();

        // invoke with a real URL
        watchList.setMainURL(tempURL);

        // mainURL should now be the URL we passed
        Object newMainURLValue = mainURLField.get(watchList);
        assertEquals("mainURL should be set to the supplied URL", tempURL, newMainURLValue);

        // fileWatchList should now contain the temporary file
        List<File> newFileWatchList = (List<File>) fileWatchListField.get(watchList);
        assertEquals("fileWatchList should contain exactly one entry", 1, newFileWatchList.size());
        assertEquals("The file in fileWatchList should be the temporary file", tempFile.getAbsolutePath(),
                newFileWatchList.get(0).getAbsolutePath());
    }
}
