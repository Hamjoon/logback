package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.net.URL;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#setMainURL(java.net.URL)}.
 * The test verifies that:
 * <ul>
 *   <li>When a {@code null} URL is supplied, the internal {@code mainURL}
 *       field is cleared and no watch is added.</li>
 *   <li>When a non‑null URL is supplied, the field is set and the watch list
 *       contains the corresponding file.</li>
 * </ul>
 */
public class ConfigurationWatchList_setMainURL_3_SBTest {

    @Test
    public void testSetMainURL() throws Exception {
        // Create a fresh instance – we only need to inspect its public state.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // -------------------------------------------------
        // 1. Passing null – should clear the main URL and not add a watch.
        // -------------------------------------------------
        watchList.setMainURL(null);
        assertNull("mainURL should be null after setting null", watchList.getMainURL());

        // The watch list should be empty.
        List<File> files = watchList.getFilesToWatch();
        assertTrue("No files should be watched after setting a null URL", files.isEmpty());

        // -------------------------------------------------
        // 2. Passing a non‑null URL – should store the URL and add a watch.
        // -------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit(); // ensure cleanup
        URL testUrl = tempFile.toURI().toURL();

        watchList.setMainURL(testUrl);
        assertEquals("mainURL should be set to the supplied URL", testUrl, watchList.getMainURL());

        // The watch list should now contain exactly the file represented by the URL.
        files = watchList.getFilesToWatch();
        assertEquals("Exactly one file should be watched", 1, files.size());
        assertEquals("The watched file should be the file represented by the URL", tempFile, files.get(0));
    }
}
