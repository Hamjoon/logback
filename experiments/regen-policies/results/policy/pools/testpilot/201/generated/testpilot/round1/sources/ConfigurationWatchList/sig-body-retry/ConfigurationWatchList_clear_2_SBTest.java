package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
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
        // Arrange: create a watch list and populate it
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // ConfigurationWatchList expects a Context, not a ContextAwareBase.
        // ContextBase is a concrete implementation of the Context interface.
        watchList.setContext(new ContextBase());

        // add a file – this also sets mainURL (convert the File to a URL)
        File file = new File("src/test/resources/dummy.xml");
        watchList.addToWatchList(file.toURI().toURL());

        // add a URL
        URL url = new URL("file:/tmp/another.xml");
        watchList.addToWatchList(url);

        // sanity check that the internal state is populated
        assertNotNull(getField(watchList, "mainURL"));
        assertFalse(((List<?>) getField(watchList, "fileWatchList")).isEmpty());
        assertFalse(((List<?>) getField(watchList, "urlWatchList")).isEmpty());

        // Act: clear the watch list
        watchList.clear();

        // Assert: all internal collections are empty and mainURL is null
        assertNull("mainURL should be null after clear()", getField(watchList, "mainURL"));
        assertTrue("fileWatchList should be empty after clear()", ((List<?>) getField(watchList, "fileWatchList")).isEmpty());
        assertTrue("urlWatchList should be empty after clear()", ((List<?>) getField(watchList, "urlWatchList")).isEmpty());
        assertTrue("lastModifiedList should be empty after clear()", ((List<?>) getField(watchList, "lastModifiedList")).isEmpty());
        assertTrue("lastHashList should be empty after clear()", ((List<?>) getField(watchList, "lastHashList")).isEmpty());
    }

    /**
     * Helper that uses reflection to read a (possibly private) field from the given object.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
