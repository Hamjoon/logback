package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#clear()}.
 *
 * The original test used methods that are not present in the current
 * {@code ConfigurationWatchList} API (e.g. {@code addFile}, {@code getFileWatchList},
 * {@code isMainURLSet()}, etc.).  This version accesses the internal state
 * via reflection, which works regardless of the visibility of those members
 * and is safe because the test resides in the same package as the class under
 * test.
 */
public class ConfigurationWatchList_clear_2_STest {

    @SuppressWarnings("unchecked")
    private static List<File> getFileWatchList(ConfigurationWatchList watchList) throws Exception {
        Field f = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        f.setAccessible(true);
        return (List<File>) f.get(watchList);
    }

    private static void setMainURL(ConfigurationWatchList watchList, URL url) throws Exception {
        // set the main URL field
        Field urlField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        urlField.setAccessible(true);
        urlField.set(watchList, url);

        // set the flag that indicates a main URL is being watched
        Field flagField = ConfigurationWatchList.class.getDeclaredField("mainWatchURL");
        flagField.setAccessible(true);
        flagField.setBoolean(watchList, true);
    }

    private static boolean isMainWatchFileSet(ConfigurationWatchList watchList) throws Exception {
        Field f = ConfigurationWatchList.class.getDeclaredField("mainWatchFile");
        f.setAccessible(true);
        return f.getBoolean(watchList);
    }

    private static boolean isMainWatchURLSet(ConfigurationWatchList watchList) throws Exception {
        Field f = ConfigurationWatchList.class.getDeclaredField("mainWatchURL");
        f.setAccessible(true);
        return f.getBoolean(watchList);
    }

    @Test
    public void testClear() throws Exception {
        // Arrange: create a watch list and populate it with a file and a main URL.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();

        // add a file to be watched (directly via the internal list)
        List<File> fileWatchList = getFileWatchList(watchList);
        fileWatchList.add(tempFile);

        // set a main URL (simulating a configuration file location)
        URL mainUrl = tempFile.toURI().toURL();
        setMainURL(watchList, mainUrl);

        // Pre‑condition checks
        assertFalse("File watch list should not be empty before clear()", fileWatchList.isEmpty());
        assertTrue("Main watch URL flag should be set before clear()", isMainWatchURLSet(watchList));

        // Act: clear the watch list.
        watchList.clear();

        // Assert: after clear the internal collections and flags must be reset.
        assertTrue("File watch list should be empty after clear()", fileWatchList.isEmpty());
        assertFalse("Main watch file flag should be cleared", isMainWatchFileSet(watchList));
        assertFalse("Main watch URL flag should be cleared", isMainWatchURLSet(watchList));
    }
}
