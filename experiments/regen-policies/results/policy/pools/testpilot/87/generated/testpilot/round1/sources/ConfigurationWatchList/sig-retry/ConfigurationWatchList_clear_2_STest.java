package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#clear()}.
 */
public class ConfigurationWatchList_clear_2_STest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a watch list
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Use reflection to obtain the internal list that holds the watched files.
        Field listField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> fileWatchList = (List<File>) listField.get(watchList);

        // Add a couple of files directly to the internal list.
        fileWatchList.add(new File("src/test/resources/logback-test1.xml"));
        fileWatchList.add(new File("src/test/resources/logback-test2.xml"));

        // Pre‑condition: the list should contain the two files we added
        assertEquals("Pre‑condition failed: expected 2 files before clear()", 2, fileWatchList.size());

        // Act: clear the watch list
        watchList.clear();

        // Assert: the internal list must be empty after clear()
        assertTrue("Watch list should be empty after clear()", fileWatchList.isEmpty());
        // Also verify that the size is zero (redundant but explicit)
        assertEquals("Size should be zero after clear()", 0, fileWatchList.size());
    }
}
