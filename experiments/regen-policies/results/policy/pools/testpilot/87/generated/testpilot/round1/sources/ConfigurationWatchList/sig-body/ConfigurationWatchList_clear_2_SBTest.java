package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchList_clear_2_SBTest {

    @Test
    public void testClear() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a ConfigurationWatchList and put it into a
        // non‑empty state (mainURL, fileWatchList and lastModifiedList).
        // -----------------------------------------------------------------
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // set a dummy main URL
        Field mainURLField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLField.setAccessible(true);
        URL dummyUrl = new URL("file:/tmp/dummy.xml");
        mainURLField.set(watchList, dummyUrl);

        // populate fileWatchList with a dummy file
        Field fileWatchListField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        fileWatchListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> fileWatchList = (List<File>) fileWatchListField.get(watchList);
        fileWatchList.add(new File("/tmp/dummy.xml"));

        // populate lastModifiedList with a dummy timestamp
        Field lastModifiedListField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
        lastModifiedListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Long> lastModifiedList = (List<Long>) lastModifiedListField.get(watchList);
        lastModifiedList.add(123456789L);

        // sanity check that the list is indeed non‑empty before the call
        assertNotNull(mainURLField.get(watchList));
        assertFalse(fileWatchList.isEmpty());
        assertFalse(lastModifiedList.isEmpty());

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        watchList.clear();

        // -----------------------------------------------------------------
        // Assert – the internal state must be cleared
        // -----------------------------------------------------------------
        assertNull("mainURL should be cleared to null", mainURLField.get(watchList));
        assertTrue("fileWatchList should be empty after clear()", fileWatchList.isEmpty());
        assertTrue("lastModifiedList should be empty after clear()", lastModifiedList.isEmpty());
    }
}
