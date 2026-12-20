package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchList_setMainURL_3_SBDTest {

    /**
     * Helper that uses reflection to obtain the internal list of files that
     * {@link ConfigurationWatchList} watches. The exact field name in the
     * reference implementation is {@code files}; if the implementation changes,
     * this helper will need to be updated accordingly.
     */
    @SuppressWarnings("unchecked")
    private static List<File> getWatchedFiles(ConfigurationWatchList watchList) throws Exception {
        Field filesField = ConfigurationWatchList.class.getDeclaredField("files");
        filesField.setAccessible(true);
        return (List<File>) filesField.get(watchList);
    }

    @Test
    public void testSetMainURL() throws Exception {
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // 1️⃣ Passing a null URL – should store null and must NOT add anything to the watch list
        watchList.setMainURL(null);
        assertNull("mainURL should be null after setting null", watchList.getMainURL());
        assertTrue("No files must be added when mainURL is null", getWatchedFiles(watchList).isEmpty());

        // 2️⃣ Passing a non‑null URL – should store the URL and add the corresponding file to the watch list
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL tempUrl = tempFile.toURI().toURL();

        watchList.setMainURL(tempUrl);
        assertEquals("mainURL must be the URL that was set", tempUrl, watchList.getMainURL());

        List<File> watched = getWatchedFiles(watchList);
        assertEquals("Exactly one file must be added to the watch list", 1, watched.size());
        assertEquals("The file added to the watch list must correspond to the URL",
                new File(tempUrl.toURI()), watched.get(0));
    }
}
