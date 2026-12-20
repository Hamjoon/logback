package ch.qos.logback.core.joran.spi;

import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchList_setMainURL_3_SBDTest {

    @Test
    public void testSetMainURL() throws Exception {
        // --------------------------------------------------------------------
        // 1) Passing a null URL – mainURL should become null and no file should be watched
        // --------------------------------------------------------------------
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // invoke with null
        watchList.setMainURL(null);

        // verify the private field 'mainURL' is null
        Field mainURLField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLField.setAccessible(true);
        assertNull("mainURL must be null after setting null", mainURLField.get(watchList));

        // verify that the internal list of files to watch is empty
        List<File> files = getFilesList(watchList);
        assertTrue("No files should be watched when mainURL is null", files.isEmpty());

        // --------------------------------------------------------------------
        // 2) Passing a non‑null URL – mainURL should be stored and the file should be watched
        // --------------------------------------------------------------------
        // create a temporary file and obtain its URL
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL testURL = tempFile.toURI().toURL();

        // invoke with a real URL
        watchList.setMainURL(testURL);

        // verify the private field now holds the supplied URL
        assertEquals("mainURL must be set to the supplied URL", testURL, mainURLField.get(watchList));

        // verify that the file corresponding to the URL has been added to the watch list
        files = getFilesList(watchList);
        assertEquals("Exactly one file must be watched after setting a non‑null URL", 1, files.size());
        assertEquals("The watched file must be the temporary file", tempFile.getAbsolutePath(),
                files.get(0).getAbsolutePath());
    }

    /**
     * Retrieves the internal list that holds the files to be watched.
     * The field name differs between Logback versions (it may be called
     * {@code files} or {@code filesToWatch}). This helper tries both.
     */
    @SuppressWarnings("unchecked")
    private List<File> getFilesList(ConfigurationWatchList watchList) throws Exception {
        Field filesField;
        try {
            filesField = ConfigurationWatchList.class.getDeclaredField("files");
        } catch (NoSuchFieldException e) {
            // fallback for newer versions where the field is named 'filesToWatch'
            filesField = ConfigurationWatchList.class.getDeclaredField("filesToWatch");
        }
        filesField.setAccessible(true);
        return (List<File>) filesField.get(watchList);
    }
}
