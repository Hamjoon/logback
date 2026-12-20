package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#getMainURL()}.
 */
public class ConfigurationWatchList_getMainURL_5_SBTest {

    @Test
    public void testGetMainURL() throws Exception {
        // Arrange: create a ConfigurationWatchList instance and inject a known URL
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        URL expectedUrl = new URL("file:/tmp/test-config.xml");

        // The field "mainURL" is package‑private in the original class.
        // Use reflection to set it directly (the class does not expose a public setter).
        Field mainUrlField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainUrlField.setAccessible(true);
        mainUrlField.set(watchList, expectedUrl);

        // Act: retrieve the URL via the public getter
        URL actualUrl = watchList.getMainURL();

        // Assert: the returned URL must be the one we injected
        assertEquals("The main URL returned by getMainURL() should match the injected value",
                     expectedUrl, actualUrl);
    }
}
