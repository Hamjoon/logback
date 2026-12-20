package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#setMainURL(java.net.URL)}.
 */
public class ConfigurationWatchList_setMainURL_3_STest {

    @Test
    public void testSetMainURL() throws Exception {
        // Arrange: create a temporary file to obtain a distinct URL
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL testUrl = tempFile.toURI().toURL();

        // Act: set the main URL on a fresh ConfigurationWatchList instance
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        watchList.setMainURL(testUrl);

        // Assert: the main URL is stored correctly
        assertEquals("Main URL should be the one that was set", testUrl, watchList.getMainURL());

        // Assert: the internal watch list contains the main URL
        // The public API no longer exposes getCopyOfURLList(); use reflection to inspect the private list.
        Field urlListField = ConfigurationWatchList.class.getDeclaredField("urlList");
        urlListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<URL> urlList = (List<URL>) urlListField.get(watchList);

        assertNotNull("Internal URL list should never be null", urlList);
        assertTrue("Internal URL list should contain the main URL after setMainURL", urlList.contains(testUrl));
    }
}
