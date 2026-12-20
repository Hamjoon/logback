package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.MalformedURLException;

/**
 * Tests for {@link ConfigurationWatchList#setMainURL(java.net.URL)}.
 */
public class ConfigurationWatchList_setMainURL_3_SDTest {

    @Test
    public void testSetMainURL() throws MalformedURLException {
        // Arrange: create the object under test
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Act & Assert: set a non‑null URL and verify it is stored correctly
        URL url = new URL("file:/tmp/logback-test.xml");
        watchList.setMainURL(url);
        assertEquals("The mainURL should be the one that was set", url, watchList.getMainURL());

        // Act & Assert: set a null URL (null values are allowed) and verify it is cleared
        watchList.setMainURL(null);
        assertNull("The mainURL should be null after setting null", watchList.getMainURL());
    }
}
