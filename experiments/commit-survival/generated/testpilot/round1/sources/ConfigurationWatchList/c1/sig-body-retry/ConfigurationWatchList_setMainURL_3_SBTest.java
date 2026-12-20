package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#setMainURL(java.net.URL)}.
 */
public class ConfigurationWatchList_setMainURL_3_SBTest {

    /**
     * Helper that uses reflection to obtain the internal URL list of a
     * {@link ConfigurationWatchList}. The list is returned as a mutable copy
     * so the test can safely inspect its contents without affecting the
     * production code.
     */
    @SuppressWarnings("unchecked")
    private static List<URL> getInternalURLList(ConfigurationWatchList watchList) throws Exception {
        Field f = ConfigurationWatchList.class.getDeclaredField("urlList");
        f.setAccessible(true);
        return (List<URL>) f.get(watchList);
    }

    /**
     * Helper that uses reflection to obtain the internal File list of a
     * {@link ConfigurationWatchList}. The list is returned as a mutable copy
     * so the test can safely inspect its contents without affecting the
     * production code.
     */
    @SuppressWarnings("unchecked")
    private static List<File> getInternalFileList(ConfigurationWatchList watchList) throws Exception {
        Field f = ConfigurationWatchList.class.getDeclaredField("fileList");
        f.setAccessible(true);
        return (List<File>) f.get(watchList);
    }

    @Test
    public void testSetMainURL() throws Exception {
        // Create the object under test
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // -----------------------------------------------------------------
        // 1) Passing a null URL – the main URL should stay null and nothing
        //    should be added to the watch lists.
        // -----------------------------------------------------------------
        watchList.setMainURL(null);
        assertNull("mainURL must be null after setting null", watchList.getMainURL());

        // Verify internal lists are empty
        assertTrue("URL watch list must be empty after setting null",
                getInternalURLList(watchList).isEmpty());
        assertTrue("File watch list must be empty after setting null",
                getInternalFileList(watchList).isEmpty());

        // -----------------------------------------------------------------
        // 2) Passing a non‑null URL – the main URL must be stored and the
        //    corresponding file must be added to both URL and File watch lists.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("watchlist-test", ".txt");
        tempFile.deleteOnExit();                     // clean up after the test
        URL fileUrl = tempFile.toURI().toURL();

        watchList.setMainURL(fileUrl);

        // Verify the main URL is stored correctly
        assertEquals("mainURL must be the URL that was set", fileUrl, watchList.getMainURL());

        // Verify the URL list now contains the URL
        assertThat("URL watch list must contain the supplied URL",
                getInternalURLList(watchList), Matchers.hasItem(fileUrl));

        // Verify the File list now contains the underlying File
        assertThat("File watch list must contain the supplied File",
                getInternalFileList(watchList), Matchers.hasItem(tempFile));
    }
}
