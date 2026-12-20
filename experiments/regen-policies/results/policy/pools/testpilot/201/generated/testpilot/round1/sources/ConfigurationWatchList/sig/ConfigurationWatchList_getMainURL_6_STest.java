package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.MD5Util;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#getMainURL()}.
 */
public class ConfigurationWatchList_getMainURL_6_STest {

    @Test
    public void testGetMainURL() throws Exception {
        // Create a fresh ConfigurationWatchList instance.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // By default no main URL should be set.
        assertNull("Main URL should be null before any configuration", watchList.getMainURL());

        // Define a deterministic URL (using the file protocol).
        URL expectedUrl = new URL("file:/tmp/logback-test.xml");

        // Set the main URL on the watch list.
        watchList.setMainURL(expectedUrl);

        // Retrieve the main URL and verify it matches the one we set.
        URL actualUrl = watchList.getMainURL();
        assertNotNull("Main URL should not be null after setting it", actualUrl);
        assertEquals("Main URL returned by getMainURL() should be the one that was set", expectedUrl, actualUrl);
    }
}
