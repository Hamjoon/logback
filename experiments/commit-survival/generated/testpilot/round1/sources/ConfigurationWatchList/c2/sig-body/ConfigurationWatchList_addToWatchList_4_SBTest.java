package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.net.URL;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurationWatchList#addToWatchList(java.net.URL)}.
 * The method delegates to {@code addAsFileToWatch(URL)} which should
 * add a file‑based URL to the internal watch list.
 */
public class ConfigurationWatchList_addToWatchList_4_SBTest {

    @Test
    public void testAddToWatchList() throws Exception {
        // ----- set‑up a real file URL -----
        File tempFile = File.createTempFile("cwl-test-", ".txt");
        tempFile.deleteOnExit();
        URL fileUrl = tempFile.toURI().toURL();

        // ----- set‑up a non‑file URL (should be ignored) -----
        URL httpUrl = new URL("http://example.com/config.xml");

        // ----- instantiate the class under test -----
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // ----- invoke the method under test with a file URL -----
        watchList.addToWatchList(fileUrl);

        // ----- invoke the method under test with a non‑file URL -----
        watchList.addToWatchList(httpUrl);

        // ----- use reflection to obtain the private watch list -----
        Field listField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> internalList = (List<File>) listField.get(watchList);

        // ----- assertions -----
        // The internal list must contain the temporary file
        assertThat("Watch list should contain the added file", internalList,
                Matchers.hasItem(tempFile));

        // The list size must be exactly 1 because the HTTP URL should be ignored
        assertEquals("Watch list should contain exactly one entry", 1, internalList.size());
    }
}
