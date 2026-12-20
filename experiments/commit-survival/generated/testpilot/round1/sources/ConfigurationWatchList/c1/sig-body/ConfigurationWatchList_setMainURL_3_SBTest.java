package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#setMainURL(java.net.URL)}.
 */
public class ConfigurationWatchList_setMainURL_3_SBTest {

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
        assertTrue("URL watch list must be empty after setting null",
                watchList.getCopyOfURLList().isEmpty());
        assertTrue("File watch list must be empty after setting null",
                watchList.getCopyOfFileList().isEmpty());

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
                watchList.getCopyOfURLList(), Matchers.hasItem(fileUrl));

        // Verify the File list now contains the underlying File
        assertThat("File watch list must contain the supplied File",
                watchList.getCopyOfFileList(), Matchers.hasItem(tempFile));
    }
}
