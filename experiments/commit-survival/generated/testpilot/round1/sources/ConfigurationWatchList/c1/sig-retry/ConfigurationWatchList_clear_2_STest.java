package ch.qos.logback.core.joran.spi;

import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchList_clear_2_STest {

    @Test
    public void testClear() {
        // Arrange: create a watch list instance
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Use reflection to add files to the internal watch list (the public API
        // does not expose an addFile method in the version used for the test)
        try {
            Field fileWatchListField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
            fileWatchListField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<File> internalList = (List<File>) fileWatchListField.get(watchList);
            internalList.add(new File("test1.xml"));
            internalList.add(new File("test2.xml"));
        } catch (Exception e) {
            fail("Unable to populate ConfigurationWatchList via reflection: " + e);
        }

        // Pre‑condition: the list should contain the two files we added
        assertEquals("Watch list should contain two entries before clear()", 2,
                watchList.getCopyOfFileWatchList().size());

        // Act: clear the watch list
        watchList.clear();

        // Assert: the internal list must be empty after clear()
        assertTrue("Watch list should be empty after clear()",
                watchList.getCopyOfFileWatchList().isEmpty());
    }
}
