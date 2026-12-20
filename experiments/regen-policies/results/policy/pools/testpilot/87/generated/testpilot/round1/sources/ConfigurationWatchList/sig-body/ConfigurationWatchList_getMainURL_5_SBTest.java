package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.net.URL;

public class ConfigurationWatchList_getMainURL_5_SBTest {

    @Test
    public void testGetMainURL() throws Exception {
        // Create an instance of ConfigurationWatchList
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // By default the mainURL should be null
        assertNull("mainURL should be null before any assignment", watchList.getMainURL());

        // Prepare a test URL
        URL testUrl = new URL("file:/tmp/config.xml");

        // Use reflection to set the private 'mainURL' field
        Field mainUrlField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainUrlField.setAccessible(true);
        mainUrlField.set(watchList, testUrl);

        // Verify that getMainURL returns the URL we set
        assertSame("getMainURL should return the URL that was set via reflection", testUrl, watchList.getMainURL());
    }
}
