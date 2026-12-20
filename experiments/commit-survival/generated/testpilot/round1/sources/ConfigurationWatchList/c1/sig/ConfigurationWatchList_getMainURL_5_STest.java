package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#getMainURL()}.
 */
public class ConfigurationWatchList_getMainURL_5_STest {

    @Test
    public void testGetMainURL() throws Exception {
        // Create a fresh ConfigurationWatchList instance.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // By default the main URL should be null.
        assertNull("Main URL should be null before it is set", watchList.getMainURL());

        // Create a temporary file to act as a configuration resource.
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL expectedUrl = tempFile.toURI().toURL();

        // Set the main URL using the public setter.
        watchList.setMainURL(expectedUrl);

        // Verify that getMainURL returns the URL we just set.
        assertEquals("Main URL should match the one that was set", expectedUrl, watchList.getMainURL());
    }
}
