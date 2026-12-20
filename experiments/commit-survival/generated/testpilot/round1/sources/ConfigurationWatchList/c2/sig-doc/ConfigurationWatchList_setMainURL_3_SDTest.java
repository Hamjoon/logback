package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.lang.reflect.Field;
import java.net.URL;
import static org.junit.Assert.*;

public class ConfigurationWatchList_setMainURL_3_SDTest {

    @Test
    public void testSetMainURL() throws Exception {
        // Arrange
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        URL url = new URL("file:/tmp/config.xml");

        // Act – set a non‑null URL
        watchList.setMainURL(url);

        // Assert – the internal field must contain the same URL
        Field mainURLField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLField.setAccessible(true);
        Object storedValue = mainURLField.get(watchList);
        assertEquals("The mainURL field should contain the URL that was set", url, storedValue);

        // Act – set a null URL (null values are allowed)
        watchList.setMainURL(null);

        // Assert – the internal field must now be null
        storedValue = mainURLField.get(watchList);
        assertNull("The mainURL field should be null after setting a null value", storedValue);
    }
}
