package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;
import java.net.MalformedURLException;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurationWatchList#getMainURL()}.
 */
public class ConfigurationWatchList_getMainURL_5_SBTest {

    @Test
    public void testGetMainURL() throws MalformedURLException, NoSuchFieldException, IllegalAccessException {
        // Create the object under test
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Initially the main URL should be null
        assertNull("mainURL should be null before it is set", watchList.getMainURL());

        // Prepare a URL to inject
        URL expectedUrl = new URL("file:/tmp/main-config.xml");

        // Use reflection to set the private 'mainURL' field (in case there is no public setter)
        Field mainUrlField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainUrlField.setAccessible(true);
        mainUrlField.set(watchList, expectedUrl);

        // Verify that getMainURL returns the URL we injected
        URL actualUrl = watchList.getMainURL();
        assertNotNull("mainURL should not be null after being set", actualUrl);
        assertThat("getMainURL should return the URL that was set", actualUrl, Matchers.sameInstance(expectedUrl));
        assertEquals("The URL returned by getMainURL should equal the expected URL", expectedUrl, actualUrl);
    }
}
