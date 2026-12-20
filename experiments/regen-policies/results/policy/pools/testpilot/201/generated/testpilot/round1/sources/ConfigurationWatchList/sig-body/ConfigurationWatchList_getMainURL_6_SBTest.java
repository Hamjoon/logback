package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#getMainURL()}.
 */
public class ConfigurationWatchList_getMainURL_6_SBTest {

    @Test
    public void testGetMainURL() throws Exception {
        // Create an instance of ConfigurationWatchList
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // By default the main URL should be null
        assertNull("mainURL should be null before it is set", watchList.getMainURL());

        // Define a sample URL and set it as the main URL
        URL expected = new URL("file:/tmp/logback-test.xml");
        watchList.setMainURL(expected);

        // Verify that getMainURL returns the exact URL instance we set
        assertSame("getMainURL should return the same instance that was set", expected, watchList.getMainURL());

        // Additionally verify that the string representation matches
        assertEquals("URL string representation should match", expected.toString(), watchList.getMainURL().toString());
    }
}
