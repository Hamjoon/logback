package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import java.net.URL;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ConfigurationWatchList_setMainURL_3_SDTest {

    @Test
    public void testSetMainURL() throws Exception {
        // Arrange
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        URL testUrl = new URL("file:/tmp/config.xml");

        // Act – set a non‑null URL
        watchList.setMainURL(testUrl);

        // Assert – the internal field should hold the same reference
        Field mainURLField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLField.setAccessible(true);
        assertSame("mainURL should be the URL that was set", testUrl, mainURLField.get(watchList));

        // Act – set a null URL (null values are allowed)
        watchList.setMainURL(null);

        // Assert – the internal field should now be null
        assertNull("mainURL should be null after setting null", mainURLField.get(watchList));
    }
}
