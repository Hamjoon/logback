package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#clear()}.
 */
public class ConfigurationWatchList_clear_2_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a watch list and populate its internal state via reflection
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // set a non‑null mainURL
        Field mainURLField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLField.setAccessible(true);
        URL dummyUrl = new URL("file:/tmp/dummy-config.xml");
        mainURLField.set(watchList, dummyUrl);

        // add a dummy file to fileWatchList
        Field fileWatchListField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        fileWatchListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> fileWatchList = (List<File>) fileWatchListField.get(watchList);
        fileWatchList.add(new File("/tmp/dummy-config.xml"));

        // add a dummy timestamp to lastModifiedList
        Field lastModifiedListField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
        lastModifiedListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Long> lastModifiedList = (List<Long>) lastModifiedListField.get(watchList);
        lastModifiedList.add(System.currentTimeMillis());

        // Pre‑condition checks: ensure the fields are indeed populated
        assertNotNull("mainURL should be set before clear()", mainURLField.get(watchList));
        assertFalse("fileWatchList should contain an element before clear()", fileWatchList.isEmpty());
        assertFalse("lastModifiedList should contain an element before clear()", lastModifiedList.isEmpty());

        // Act: invoke clear()
        watchList.clear();

        // Assert: all internal collections are empty and mainURL is null
        assertNull("mainURL must be null after clear()", mainURLField.get(watchList));
        assertTrue("fileWatchList must be empty after clear()", fileWatchList.isEmpty());
        assertTrue("lastModifiedList must be empty after clear()", lastModifiedList.isEmpty());
    }
}
