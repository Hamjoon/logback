package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#setMainURL(java.net.URL)}.
 *
 * The original test tried to verify a private method {@code addAsFileToWatch(URL)}.
 * Since private methods cannot be verified with Mockito, the test now checks the
 * observable side‑effects of {@code setMainURL}: the {@code mainURL} field is set
 * correctly and the internal list of files to watch is updated (or not updated)
 * accordingly.
 */
public class ConfigurationWatchList_setMainURL_3_SBDTest {

    @Test
    public void testSetMainURL() throws Exception {
        // ---------- non‑null URL ----------
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        URL url = new URL("file:/tmp/config.xml");
        watchList.setMainURL(url);

        // verify that the protected addAsFileToWatch(URL) effect took place:
        // the internal list of files to watch should contain the file represented by the URL
        Field filesField = ConfigurationWatchList.class.getDeclaredField("files");
        filesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> files = (List<File>) filesField.get(watchList);
        assertEquals("Exactly one file should be added to the watch list", 1, files.size());
        assertEquals("The file added should correspond to the URL passed to setMainURL",
                new File(url.getFile()), files.get(0));

        // verify that the internal field mainURL was set correctly
        Field mainURLField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLField.setAccessible(true);
        assertSame("mainURL field should contain the URL passed to setMainURL",
                url, mainURLField.get(watchList));

        // ---------- null URL ----------
        ConfigurationWatchList watchListNull = new ConfigurationWatchList();

        watchListNull.setMainURL(null);

        // No file should be added when the argument is null
        Field filesFieldNull = ConfigurationWatchList.class.getDeclaredField("files");
        filesFieldNull.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> filesNull = (List<File>) filesFieldNull.get(watchListNull);
        assertTrue("No files should be added when setMainURL(null) is called", filesNull.isEmpty());

        // the internal field mainURL must be null
        Field mainURLFieldNull = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLFieldNull.setAccessible(true);
        assertNull("mainURL field should be null after setMainURL(null)",
                mainURLFieldNull.get(watchListNull));
    }
}
