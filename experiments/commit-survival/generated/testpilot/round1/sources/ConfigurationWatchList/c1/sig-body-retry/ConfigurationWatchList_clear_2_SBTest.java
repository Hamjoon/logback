package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.List;

/**
 * Tests the {@link ConfigurationWatchList#clear()} method.
 *
 * The original test used package‑private API that is not visible to the test
 * class.  This version accesses the required members via reflection, which
 * keeps the test behaviour identical while compiling against the public API
 * of Logback.
 */
public class ConfigurationWatchList_clear_2_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a watch list and populate it with a main URL and a file entry.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Create a temporary file to use as a watchable resource.
        File tempFile = File.createTempFile("cwl-test", ".tmp");
        tempFile.deleteOnExit(); // ensure cleanup

        URL fileUrl = tempFile.toURI().toURL();

        // Set the main URL (public API)
        watchList.setMainURL(fileUrl);

        // The addFile(URL) method is package‑private in Logback, so we invoke it via reflection.
        Method addFileMethod = ConfigurationWatchList.class.getDeclaredMethod("addFile", URL.class);
        addFileMethod.setAccessible(true);
        addFileMethod.invoke(watchList, fileUrl);

        // Verify pre‑conditions using reflection to read the private collections.
        assertNotNull("main URL should be set before clear()", watchList.getMainURL());

        Field fileWatchListField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        fileWatchListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> fileWatchList = (List<File>) fileWatchListField.get(watchList);

        Field lastModifiedListField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
        lastModifiedListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Long> lastModifiedList = (List<Long>) lastModifiedListField.get(watchList);

        assertEquals("file watch list should contain one entry before clear()", 1, fileWatchList.size());
        assertEquals("last‑modified list should contain one entry before clear()", 1, lastModifiedList.size());

        // Act: clear the watch list.
        watchList.clear();

        // Assert: all internal collections are emptied and main URL is null.
        assertNull("main URL should be null after clear()", watchList.getMainURL());

        // Re‑read the private fields after clear().
        fileWatchList = (List<File>) fileWatchListField.get(watchList);
        lastModifiedList = (List<Long>) lastModifiedListField.get(watchList);

        assertTrue("file watch list should be empty after clear()", fileWatchList.isEmpty());
        assertTrue("last‑modified list should be empty after clear()", lastModifiedList.isEmpty());
    }
}
